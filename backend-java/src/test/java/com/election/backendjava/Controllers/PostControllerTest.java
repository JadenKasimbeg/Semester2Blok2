package com.election.backendjava.Controllers;

import com.election.backendjava.Models.Post;
import com.election.backendjava.Models.User;
import com.election.backendjava.Repositories.UserRepository;
import com.election.backendjava.Services.PostService;
import com.election.backendjava.Utils.JwtUtil;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PostControllerTest {

    @InjectMocks
    private PostController postController;

    @Mock
    private PostService postService;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private UserRepository userRepository;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    /**
     * Test start: createPost - successful post with valid jwt token + user
     * Verwacht: post saved with user
     */
    @Test
    void createPost_success() {
        // Arrange: maak een Post en een User
        Post post = new Post();
        post.setContent("Dit is een testbericht");
        User user = new User();
        user.setEmail("test@example.com");
        user.setName("Test User");

        String token = "valid.token";
        String authHeader = "Bearer " + token;

        // Stub jwtUtil en userRepository
        when(jwtUtil.validateTokenAndGetEmail(token)).thenReturn("test@example.com");
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));

        // Stub postService.save om precies de post terug te geven die hij krijgt
        when(postService.save(any(Post.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        ResponseEntity<?> response = postController.createPost(post, authHeader);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        Post result = (Post) response.getBody();

        // Assert
        assertNotNull(result);
        assertEquals(user, result.getUser());
        assertEquals("Dit is een testbericht", result.getContent());

        System.out.println("Test createPost_success geslaagd: Post succesvol opgeslagen met gebruiker " + result.getUser().getEmail() + result.getContent());
    }

    /**
     * Test start: createPost - try to create post without authorization
     * Verwacht: http response 401
     */
    @Test
    void createPost_noAuthHeader_returnsUnauthorized() {
        Post post = new Post();

        // Act
        ResponseEntity<?> response = postController.createPost(post, null);

        // Assert
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("Authorization header required", response.getBody());

        System.out.println("Test createPost_noAuthHeader_returnsUnauthorized geslaagd:" + response.getStatusCode() + response.getBody());
    }


    /**
     * Test start: createPost - try to create post with invalid Token
     * Expected: JWTException by invalid token
     */
    @Test
    void createPost_invalidToken_throwsException() {
        Post post = new Post();
        String authHeader = "Bearer invalid.token";

        when(jwtUtil.validateTokenAndGetEmail("invalid.token")).thenThrow(new JwtException("Invalid token"));

        ResponseEntity<?> response = postController.createPost(post, authHeader);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("Invalid JWT Token", response.getBody());

        System.out.println("Test createPost_invalidToken_throwsException geslaagd: Ongeldig token leidt tot exceptie" + response.getStatusCode() + response.getBody());
    }

    /**
     * Test start: createPost - poging tot maken post met niet-bestaande gebruiker
     * Verwacht: NoSuchElementException door orElseThrow
     */
    @Test
    void createPost_userNotFound_throwsException() {
        Post post = new Post();
        post.setContent("Content");
        String token = "valid.token";
        String authHeader = "Bearer " + token;

        when(jwtUtil.validateTokenAndGetEmail(token)).thenReturn("notfound@example.com");
        when(userRepository.findByEmail("notfound@example.com")).thenReturn(Optional.empty());

        ResponseEntity<?> response = postController.createPost(post, authHeader);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("User not found", response.getBody());

        System.out.println("Test createPost_userNotFound_returnNotFound geslaagd: Gebruiker niet gevonden leidt tot 404 " + response.getStatusCode() + response.getBody());
    }

    /**
     * Test start: createPost - poging tot opslaan post faalt (bijv. database fout)
     * Verwacht: RuntimeException met foutmelding
     */
    @Test
    void createPost_saveFails_throwsException() {
        Post post = new Post();
        post.setContent("Content");
        User user = new User();
        user.setEmail("test@example.com");
        String token = "valid.token";
        String authHeader = "Bearer " + token;

        when(jwtUtil.validateTokenAndGetEmail(token)).thenReturn("test@example.com");
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(postService.save(any(Post.class))).thenThrow(new RuntimeException("DB error"));

        ResponseEntity<?> response = postController.createPost(post, authHeader);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("Error creating post", response.getBody());

        System.out.println("Test createPost_saveFails_throwsException geslaagd: Opslaan faalt correct met exceptie" + response.getStatusCode() + response.getBody());
    }

    /**
     * Test start: getAllPosts - ophalen posts als database geen posts heeft
     * Verwacht: lege lijst terug
     */
    @Test
    void getAllPosts_emptyList() {
        // Arrange
        when(postService.getAllPosts()).thenReturn(new ArrayList<>());

        // Act
        List<Post> posts = postController.getAllPosts().getBody();

        // Assert
        assertNotNull(posts);
        assertTrue(posts.isEmpty());

        System.out.println("Test getAllPosts_emptyList geslaagd: Geen posts aanwezig, lege lijst terug: " + posts.size());
    }

    /**
     * Test start: getAllPosts - ophalen posts als database posts heeft
     * Verwacht: lijst met posts terug, controleer inhoud
     */
    @Test
    void getAllPosts_returnsList() {
        // Arrange: lijst van twee posts met inhoud
        Post p1 = new Post();
        p1.setContent("Post 1");
        p1.setTimestamp(LocalDateTime.now());

        Post p2 = new Post();
        p2.setContent("Post 2");
        p2.setTimestamp(LocalDateTime.now().minusDays(1));

        List<Post> mockPosts = List.of(p1, p2);
        when(postService.getAllPosts()).thenReturn(mockPosts);

        // Act
        List<Post> result = postController.getAllPosts().getBody();

        // Assert
        assertEquals(2, result.size());
        assertEquals("Post 1", result.get(0).getContent());

        System.out.println("Test getAllPosts_returnsList geslaagd: " + result.size() + " posts opgehaald uit database");
    }
}

package com.election.backendjava.Services;

import com.election.backendjava.Models.Post;
import com.election.backendjava.Models.User;
import com.election.backendjava.Repositories.PostRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PostServiceTest {

    @Mock
    private PostRepository postRepository;

    @InjectMocks
    private PostService postService;

    private Post samplePost;
    private User sampleUser;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        // Simuleer een user
        sampleUser = new User();
        sampleUser.setId(1L);
        sampleUser.setName("testuser");
        sampleUser.setEmail("test@example.com");

        // Simuleer een post
        samplePost = new Post("Test content");
        samplePost.setId(1L);
        samplePost.setUser(sampleUser);
        samplePost.setTimestamp(LocalDateTime.now());
    }

    @Test
    void savePost_shouldReturnSavedPostWithUser() {
        when(postRepository.save(any(Post.class))).thenReturn(samplePost);

        Post saved = postService.save(samplePost);

        assertNotNull(saved);
        assertEquals("Test content", saved.getContent());
        assertNotNull(saved.getUser());
        assertEquals("testuser", saved.getUser().getName());
        verify(postRepository, times(1)).save(samplePost);

        System.out.println("✅ savePost: user = " + saved.getUser().getName() + ", content = " + saved.getContent());
    }

    @Test
    void getAllPosts_shouldReturnAllPostsWithUsers() {
        Post post2 = new Post("Another post");
        post2.setId(2L);
        post2.setUser(sampleUser);

        List<Post> posts = Arrays.asList(samplePost, post2);
        when(postRepository.findAll()).thenReturn(posts);

        List<Post> result = postService.getAllPosts();

        assertEquals(2, result.size());
        assertEquals("testuser", result.get(0).getUser().getName());
        verify(postRepository, times(1)).findAll();

        System.out.println("✅ getAllPosts: result.size() = " + result.size());
    }

    @Test
    void savePost_withNullUser_shouldFail() {
        samplePost.setUser(null);

        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            postService.save(samplePost);
        });

        assertEquals("Post must have a user.", exception.getMessage());

        System.out.println("✅ savePost_withNullUser: exception message = " + exception.getMessage());
    }

    @Test
    void getAllPosts_whenEmpty_shouldReturnEmptyList() {
        when(postRepository.findAll()).thenReturn(Collections.emptyList());

        List<Post> result = postService.getAllPosts();

        assertTrue(result.isEmpty());
        verify(postRepository).findAll();

        System.out.println("✅ getAllPosts_empty: result.size() = " + result.size());
    }

    @Test
    void savePost_shouldHaveTimestampSetAutomatically() {
        Post newPost = new Post("New test post");
        newPost.setUser(sampleUser);

        when(postRepository.save(any(Post.class))).thenReturn(newPost);

        Post result = postService.save(newPost);

        assertNotNull(result.getTimestamp());
        assertTrue(result.getTimestamp().isBefore(LocalDateTime.now().plusSeconds(1)));

        System.out.println("✅ savePost_timestamp: timestamp = " + result.getTimestamp());
    }
}
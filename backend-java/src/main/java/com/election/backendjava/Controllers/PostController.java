package com.election.backendjava.Controllers;

import com.election.backendjava.Models.Post;
import com.election.backendjava.Models.User;
import com.election.backendjava.Repositories.UserRepository;
import com.election.backendjava.Services.PostService;
import com.election.backendjava.Utils.JwtUtil;
import io.jsonwebtoken.JwtException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * REST controller for managing posts.
 * Provides endpoints to create and retrieve posts.
 */
@RestController
@RequestMapping("/posts")
@CrossOrigin(origins = "http://localhost:5173") // Vue dev server port
public class PostController {

    private static final Logger logger = LoggerFactory.getLogger(PostController.class);

    @Autowired
    private PostService postService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserRepository userRepository;


    /**
     * Creates a new post associated with the authenticated user.
     *
     * @param post       the post data from the request body
     * @param authHeader the authorization header containing the JWT token
     * @return ResponseEntity containing the saved post and HTTP status code:
     *         <ul>
     *             <li>201 Created - if the post is successfully created</li>
     *             <li>401 Unauthorized - if the Authorization header is missing</li>
     *             <li>404 Not Found - if the user associated with the token does not exist</li>
     *             <li>500 Internal Server Error - for other unexpected errors</li>
     *         </ul>
     */
    @PostMapping
    public ResponseEntity<?> createPost(@RequestBody Post post,
                                        @RequestHeader(value = "Authorization", required = false) String authHeader) {
        logger.info("Received request to create post");

        if (authHeader == null) {
            logger.warn("Missing Authorization header in request to create post");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Authorization header required");
        }

        logger.debug("Authorization header: {}", authHeader);

        try {
            String token = authHeader.replace("Bearer ", "");
            logger.debug("Extracted token: {}", token);

            String email = jwtUtil.validateTokenAndGetEmail(token);
            logger.debug("Token validated for email: {}", email);

            User user = userRepository.findByEmail(email).orElseThrow(() -> new NoSuchElementException("User not found"));
            post.setUser(user);

            Post savedPost = postService.save(post);
            logger.info("Post created successfully by user: {}", email);

            return ResponseEntity.status(HttpStatus.CREATED).body(savedPost);

        }catch (JwtException e) {
            logger.error("Invalid JWT token: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid JWT Token");
        } catch (NoSuchElementException e) {
            logger.error("User not found: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
        } catch (Exception e) {
            logger.error("Error creating post: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error creating post");
        }
    }

    /**
     * Retrieves all posts.
     *
     * @return ResponseEntity containing a list of all posts and HTTP status code:
     *         <ul>
     *             <li>200 OK - if posts are successfully retrieved</li>
     *             <li>204 No content - if there are 0 posts </li>
     *         </ul>
     */
    @GetMapping
    public ResponseEntity<List<Post>> getAllPosts() {
        logger.info("Fetching all posts");
        List<Post> posts = postService.getAllPosts();

        if (posts.isEmpty()) {
            logger.info("No posts found");
            return ResponseEntity.noContent().build(); // 204 No Content
        }
        return ResponseEntity.ok(posts); // 200 OK with list of posts
    }

}

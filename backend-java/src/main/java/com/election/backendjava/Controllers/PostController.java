package com.election.backendjava.Controllers;

import com.election.backendjava.Models.Post;
import com.election.backendjava.Models.User;
import com.election.backendjava.Repositories.UserRepository;
import com.election.backendjava.Services.PostService;
import com.election.backendjava.Utils.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
     * @param post the post data from the request body
     * @param authHeader the authorization header containing the JWT token
     * @return the saved post
     */
    @PostMapping
    public Post createPost(@RequestBody Post post, @RequestHeader(value = "Authorization", required = false) String authHeader) {
        logger.info("Received request to create post");

        if (authHeader == null) {
            logger.warn("Missing Authorization header in request to create post");
            throw new RuntimeException("Authorization header required");
        }

        logger.debug("Authorization header: {}", authHeader);

        try {
            String token = authHeader.replace("Bearer ", "");
            logger.debug("Extracted token: {}", token);

            String email = jwtUtil.validateTokenAndGetEmail(token);
            logger.debug("Token validated for email: {}", email);

            User user = userRepository.findByEmail(email).orElseThrow();
            post.setUser(user);

            Post savedPost = postService.save(post);
            logger.info("Post created successfully by user: {}", email);

            return savedPost;
        } catch (Exception e) {
            logger.error("Error creating post: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Retrieves all posts.
     *
     * @return list of all posts
     */
    @GetMapping
    public List<Post> getAllPosts() {
        logger.info("Fetching all posts");
        return postService.getAllPosts();
    }
}

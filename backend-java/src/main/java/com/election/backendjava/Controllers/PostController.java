package com.election.backendjava.Controllers;

import com.election.backendjava.Models.Post;
import com.election.backendjava.Models.User;
import com.election.backendjava.Repositories.UserRepository;
import com.election.backendjava.Services.PostService;
import com.election.backendjava.Utils.JwtUtil;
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
    public Post createPost(@RequestBody Post post, @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        String email = jwtUtil.validateTokenAndGetEmail(token);
        User user = userRepository.findByEmail(email).orElseThrow();
        post.setUser(user);
        return postService.save(post);
    }

    /**
     * Retrieves all posts.
     *
     * @return list of all posts
     */
    @GetMapping
    public List<Post> getAllPosts() {
        return postService.getAllPosts();
    }
}

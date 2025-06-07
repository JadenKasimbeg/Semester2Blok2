package com.election.backendjava.Controllers;

import com.election.backendjava.Models.Post;
import com.election.backendjava.Models.User;
import com.election.backendjava.Repositories.UserRepository;
import com.election.backendjava.Services.PostService;
import com.election.backendjava.Utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/posts")
@CrossOrigin(origins = "http://localhost:5173") // Vue dev server poort
public class PostController {

    @Autowired
    private PostService postService;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private UserRepository userRepository;

    @PostMapping
    public Post createPost(@RequestBody Post post, @RequestHeader("Authorization")String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        String email = jwtUtil.validateTokenAndGetEmail(token);
        User user = userRepository.findByEmail(email).orElseThrow();
        post.setUser(user);
        return postService.save(post);
    }

    @GetMapping
    public List<Post> getAllPosts() {
        return postService.getAllPosts();
    }
}

package com.election.backendjava.Services;

import com.election.backendjava.Models.Post;
import com.election.backendjava.Repositories.PostRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service layer for handling business logic related to posts.
 */
@Service
public class PostService {

    @Autowired
    private PostRepository postRepository;

    /**
     * Saves a post to the database.
     *
     * @param post the post to save
     * @return the saved post
     */
    public Post save(Post post) {
        if (post.getUser() == null) {
            throw new IllegalArgumentException("Post must have a user.");
        }
        return postRepository.save(post);
    }

    /**
     * Retrieves all posts from the database.
     *
     * @return list of all posts
     */
    public List<Post> getAllPosts() {
        return postRepository.findAll();
    }
}

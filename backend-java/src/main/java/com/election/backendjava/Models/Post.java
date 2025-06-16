package com.election.backendjava.Models;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entity representing a post created by a user.
 */
@Entity
@Table(name = "posts")
public class Post {

    /**
     * The user who created the post.
     */
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /**
     * The unique identifier of the post.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Content of the post.
     */
    private String content;

    /**
     * Timestamp of when the post was created.
     */
    private LocalDateTime timestamp;

    /**
     * Default constructor initializes the timestamp to the current time.
     */
    public Post() {
        this.timestamp = LocalDateTime.now();
    }

    /**
     * Constructor with content, initializes timestamp to current time.
     *
     * @param content the content of the post
     */
    public Post(String content) {
        this.content = content;
        this.timestamp = LocalDateTime.now();
    }

    // Getters and Setters

    /**
     * Gets the ID of the post.
     *
     * @return the post ID
     */
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Gets the content of the post.
     *
     * @return the post content
     */
    public String getContent() {
        return content;
    }

    /**
     * Sets the content of the post.
     *
     * @param content the content to set
     */
    public void setContent(String content) {
        this.content = content;
    }

    /**
     * Gets the timestamp of the post.
     *
     * @return the timestamp
     */
    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    /**
     * Sets the timestamp of the post.
     *
     * @param timestamp the timestamp to set
     */
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    /**
     * Gets the user who created the post.
     *
     * @return the user
     */
    public User getUser() {
        return user;
    }

    /**
     * Sets the user who created the post.
     *
     * @param user the user to set
     */
    public void setUser(User user) {
        this.user = user;
    }
}

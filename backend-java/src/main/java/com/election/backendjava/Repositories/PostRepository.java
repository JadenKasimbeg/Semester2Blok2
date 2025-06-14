package com.election.backendjava.Repositories;

import com.election.backendjava.Models.Post;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository interface for Post entities.
 * Provides CRUD operations via JpaRepository.
 */
public interface PostRepository extends JpaRepository<Post, Long> {}

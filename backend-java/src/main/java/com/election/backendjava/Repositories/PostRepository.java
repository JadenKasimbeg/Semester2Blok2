package com.election.backendjava.Repositories;

import com.election.backendjava.Models.Post;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PostRepository extends JpaRepository<Post, Long> {}

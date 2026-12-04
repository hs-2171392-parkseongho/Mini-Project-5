package com.example.bookmanager.api.repository;

import com.example.bookmanager.api.domain.Comment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommentRepository extends JpaRepository<Comment, Long> {
}

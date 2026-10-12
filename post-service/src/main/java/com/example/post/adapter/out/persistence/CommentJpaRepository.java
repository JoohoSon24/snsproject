package com.example.post.adapter.out.persistence;

import com.example.post.domain.Comment;
import com.example.post.domain.PostStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

interface CommentJpaRepository extends JpaRepository<Comment, Long> {

    List<Comment> findByPostIdAndStatusOrderByCreatedAtAsc(Long postId, PostStatus status);
}

package com.example.post.adapter.out.persistence;

import com.example.post.application.port.out.CommentPort;
import com.example.post.domain.Comment;
import com.example.post.domain.PostStatus;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class CommentPersistenceAdapter implements CommentPort {

    private final CommentJpaRepository jpaRepository;

    public CommentPersistenceAdapter(CommentJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Comment save(Comment comment) {
        return jpaRepository.save(comment);
    }

    @Override
    public Optional<Comment> findById(Long id) {
        return jpaRepository.findById(id);
    }

    @Override
    public List<Comment> findByPostIdAndStatus(Long postId, PostStatus status) {
        return jpaRepository.findByPostIdAndStatusOrderByCreatedAtAsc(postId, status);
    }
}

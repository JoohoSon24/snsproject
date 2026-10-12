package com.example.post.application.port.out;

import com.example.post.domain.Comment;
import com.example.post.domain.PostStatus;

import java.util.List;
import java.util.Optional;

public interface CommentPort {

    Comment save(Comment comment);

    Optional<Comment> findById(Long id);

    List<Comment> findByPostIdAndStatus(Long postId, PostStatus status);
}

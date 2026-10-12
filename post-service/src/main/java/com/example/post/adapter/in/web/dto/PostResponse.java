package com.example.post.adapter.in.web.dto;

import com.example.post.domain.Post;

import java.time.LocalDateTime;
import java.util.List;

public record PostResponse(
        Long id,
        Long authorId,
        String content,
        List<String> hashtags,
        String status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static PostResponse from(Post post) {
        return new PostResponse(
                post.getId(),
                post.getAuthorId(),
                post.getContent(),
                post.getHashtags(),
                post.getStatus().name(),
                post.getCreatedAt(),
                post.getUpdatedAt()
        );
    }
}

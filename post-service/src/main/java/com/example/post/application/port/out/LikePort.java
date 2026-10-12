package com.example.post.application.port.out;

import com.example.post.domain.Like;

import java.util.Optional;

public interface LikePort {

    Like save(Like like);

    void delete(Like like);

    Optional<Like> findByPostIdAndMemberId(Long postId, Long memberId);

    long countByPostId(Long postId);
}

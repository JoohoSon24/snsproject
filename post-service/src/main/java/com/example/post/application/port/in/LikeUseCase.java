package com.example.post.application.port.in;

public interface LikeUseCase {

    void toggleLike(Long postId, Long memberId);

    long getLikeCount(Long postId);

    boolean isLiked(Long postId, Long memberId);
}

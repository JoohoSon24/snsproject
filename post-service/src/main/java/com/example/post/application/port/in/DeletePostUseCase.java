package com.example.post.application.port.in;

public interface DeletePostUseCase {

    void deletePost(Long postId, Long requesterId);
}

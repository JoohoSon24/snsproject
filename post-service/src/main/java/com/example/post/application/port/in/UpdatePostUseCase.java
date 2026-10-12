package com.example.post.application.port.in;

import java.util.List;

public interface UpdatePostUseCase {

    void updatePost(UpdatePostCommand command);

    record UpdatePostCommand(Long postId, Long requesterId, String content, List<String> hashtags) {}
}

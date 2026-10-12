package com.example.post.application.port.in;

import java.util.List;

public interface CreatePostUseCase {

    Long createPost(CreatePostCommand command);

    record CreatePostCommand(Long authorId, String content, List<String> hashtags) {}
}

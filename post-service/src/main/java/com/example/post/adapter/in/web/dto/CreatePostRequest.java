package com.example.post.adapter.in.web.dto;

import com.example.post.application.port.in.CreatePostUseCase.CreatePostCommand;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreatePostRequest(
        @NotBlank(message = "내용을 입력해주세요.")
        @Size(max = 2000, message = "게시물은 2000자 이하여야 합니다.")
        String content,

        List<String> hashtags
) {
    public CreatePostCommand toCommand(Long authorId) {
        return new CreatePostCommand(authorId, content, hashtags);
    }
}

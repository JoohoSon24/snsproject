package com.example.post.adapter.in.web.dto;

import com.example.post.application.port.in.CommentUseCase.CreateCommentCommand;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCommentRequest(
        Long parentId,

        @NotBlank(message = "댓글 내용을 입력해주세요.")
        @Size(max = 500, message = "댓글은 500자 이하여야 합니다.")
        String content
) {
    public CreateCommentCommand toCommand(Long postId, Long authorId) {
        return new CreateCommentCommand(postId, authorId, parentId, content);
    }
}

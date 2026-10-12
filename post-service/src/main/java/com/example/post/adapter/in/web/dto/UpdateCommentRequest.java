package com.example.post.adapter.in.web.dto;

import com.example.post.application.port.in.CommentUseCase.UpdateCommentCommand;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateCommentRequest(
        @NotBlank(message = "댓글 내용을 입력해주세요.")
        @Size(max = 500, message = "댓글은 500자 이하여야 합니다.")
        String content
) {
    public UpdateCommentCommand toCommand(Long commentId, Long requesterId) {
        return new UpdateCommentCommand(commentId, requesterId, content);
    }
}

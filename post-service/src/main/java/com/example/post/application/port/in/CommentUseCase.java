package com.example.post.application.port.in;

import com.example.post.domain.Comment;

import java.util.List;

public interface CommentUseCase {

    Long createComment(CreateCommentCommand command);

    List<Comment> getComments(Long postId);

    void updateComment(UpdateCommentCommand command);

    void deleteComment(Long commentId, Long requesterId);

    record CreateCommentCommand(Long postId, Long authorId, Long parentId, String content) {}

    record UpdateCommentCommand(Long commentId, Long requesterId, String content) {}
}

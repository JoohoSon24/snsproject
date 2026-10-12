package com.example.post.application.service;

import com.example.post.application.port.in.CommentUseCase;
import com.example.post.application.port.out.CommentPort;
import com.example.post.domain.Comment;
import com.example.post.domain.PostStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CommentService implements CommentUseCase {

    private final CommentPort commentPort;

    public CommentService(CommentPort commentPort) {
        this.commentPort = commentPort;
    }

    @Override
    public Long createComment(CreateCommentCommand command) {
        Comment comment = Comment.create(
                command.postId(),
                command.authorId(),
                command.parentId(),
                command.content()
        );
        return commentPort.save(comment).getId();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Comment> getComments(Long postId) {
        return commentPort.findByPostIdAndStatus(postId, PostStatus.ACTIVE);
    }

    @Override
    public void updateComment(UpdateCommentCommand command) {
        Comment comment = commentPort.findById(command.commentId())
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 댓글입니다."));
        if (!comment.isOwnedBy(command.requesterId())) {
            throw new IllegalArgumentException("수정 권한이 없습니다.");
        }
        comment.update(command.content());
    }

    @Override
    public void deleteComment(Long commentId, Long requesterId) {
        Comment comment = commentPort.findById(commentId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 댓글입니다."));
        if (!comment.isOwnedBy(requesterId)) {
            throw new IllegalArgumentException("삭제 권한이 없습니다.");
        }
        comment.delete();
    }
}

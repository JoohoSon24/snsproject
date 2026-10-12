package com.example.post.adapter.in.web;

import com.example.common.response.ApiResponse;
import com.example.post.adapter.in.web.dto.CommentResponse;
import com.example.post.adapter.in.web.dto.CreateCommentRequest;
import com.example.post.adapter.in.web.dto.UpdateCommentRequest;
import com.example.post.application.port.in.CommentUseCase;
import com.example.post.application.port.out.TokenPort;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/posts/{postId}/comments")
public class CommentController {

    private final CommentUseCase commentUseCase;
    private final TokenPort tokenPort;

    public CommentController(CommentUseCase commentUseCase, TokenPort tokenPort) {
        this.commentUseCase = commentUseCase;
        this.tokenPort = tokenPort;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Long>> createComment(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long postId,
            @RequestBody @Valid CreateCommentRequest request) {
        Long authorId = extractMemberId(authHeader);
        Long commentId = commentUseCase.createComment(request.toCommand(postId, authorId));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(commentId));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CommentResponse>>> getComments(@PathVariable Long postId) {
        List<CommentResponse> comments = commentUseCase.getComments(postId).stream()
                .map(CommentResponse::from).toList();
        return ResponseEntity.ok(ApiResponse.ok(comments));
    }

    @PutMapping("/{commentId}")
    public ResponseEntity<ApiResponse<Void>> updateComment(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long postId,
            @PathVariable Long commentId,
            @RequestBody @Valid UpdateCommentRequest request) {
        Long requesterId = extractMemberId(authHeader);
        commentUseCase.updateComment(request.toCommand(commentId, requesterId));
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @DeleteMapping("/{commentId}")
    public ResponseEntity<ApiResponse<Void>> deleteComment(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long postId,
            @PathVariable Long commentId) {
        Long requesterId = extractMemberId(authHeader);
        commentUseCase.deleteComment(commentId, requesterId);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    private Long extractMemberId(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new IllegalArgumentException("Authorization 헤더가 올바르지 않습니다.");
        }
        return tokenPort.extractMemberId(authHeader.substring(7));
    }
}

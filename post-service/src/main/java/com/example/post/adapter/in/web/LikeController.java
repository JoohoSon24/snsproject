package com.example.post.adapter.in.web;

import com.example.common.response.ApiResponse;
import com.example.post.application.port.in.LikeUseCase;
import com.example.post.application.port.out.TokenPort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts/{postId}/likes")
public class LikeController {

    private final LikeUseCase likeUseCase;
    private final TokenPort tokenPort;

    public LikeController(LikeUseCase likeUseCase, TokenPort tokenPort) {
        this.likeUseCase = likeUseCase;
        this.tokenPort = tokenPort;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Void>> toggleLike(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long postId) {
        Long memberId = extractMemberId(authHeader);
        likeUseCase.toggleLike(postId, memberId);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @GetMapping("/count")
    public ResponseEntity<ApiResponse<Long>> getLikeCount(@PathVariable Long postId) {
        return ResponseEntity.ok(ApiResponse.ok(likeUseCase.getLikeCount(postId)));
    }

    @GetMapping("/status")
    public ResponseEntity<ApiResponse<Boolean>> isLiked(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long postId) {
        Long memberId = extractMemberId(authHeader);
        return ResponseEntity.ok(ApiResponse.ok(likeUseCase.isLiked(postId, memberId)));
    }

    private Long extractMemberId(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new IllegalArgumentException("Authorization 헤더가 올바르지 않습니다.");
        }
        return tokenPort.extractMemberId(authHeader.substring(7));
    }
}

package com.example.post.adapter.in.web;

import com.example.common.response.ApiResponse;
import com.example.post.adapter.in.web.dto.PostResponse;
import com.example.post.application.port.in.BookmarkUseCase;
import com.example.post.application.port.out.TokenPort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class BookmarkController {

    private final BookmarkUseCase bookmarkUseCase;
    private final TokenPort tokenPort;

    public BookmarkController(BookmarkUseCase bookmarkUseCase, TokenPort tokenPort) {
        this.bookmarkUseCase = bookmarkUseCase;
        this.tokenPort = tokenPort;
    }

    @PostMapping("/api/posts/{postId}/bookmarks")
    public ResponseEntity<ApiResponse<Void>> toggleBookmark(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long postId) {
        Long memberId = extractMemberId(authHeader);
        bookmarkUseCase.toggleBookmark(postId, memberId);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @GetMapping("/api/posts/{postId}/bookmarks/status")
    public ResponseEntity<ApiResponse<Boolean>> isBookmarked(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long postId) {
        Long memberId = extractMemberId(authHeader);
        return ResponseEntity.ok(ApiResponse.ok(bookmarkUseCase.isBookmarked(postId, memberId)));
    }

    @GetMapping("/api/members/me/bookmarks")
    public ResponseEntity<ApiResponse<List<PostResponse>>> getMyBookmarks(
            @RequestHeader("Authorization") String authHeader) {
        Long memberId = extractMemberId(authHeader);
        List<PostResponse> posts = bookmarkUseCase.getBookmarkedPosts(memberId).stream()
                .map(PostResponse::from).toList();
        return ResponseEntity.ok(ApiResponse.ok(posts));
    }

    private Long extractMemberId(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new IllegalArgumentException("Authorization 헤더가 올바르지 않습니다.");
        }
        return tokenPort.extractMemberId(authHeader.substring(7));
    }
}

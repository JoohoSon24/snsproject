package com.example.post.adapter.in.web;

import com.example.common.response.ApiResponse;
import com.example.post.adapter.in.web.dto.CreatePostRequest;
import com.example.post.adapter.in.web.dto.PostResponse;
import com.example.post.adapter.in.web.dto.UpdatePostRequest;
import com.example.post.application.port.in.CreatePostUseCase;
import com.example.post.application.port.in.DeletePostUseCase;
import com.example.post.application.port.in.GetPostUseCase;
import com.example.post.application.port.in.UpdatePostUseCase;
import com.example.post.application.port.out.TokenPort;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final CreatePostUseCase createPostUseCase;
    private final GetPostUseCase getPostUseCase;
    private final UpdatePostUseCase updatePostUseCase;
    private final DeletePostUseCase deletePostUseCase;
    private final TokenPort tokenPort;

    public PostController(CreatePostUseCase createPostUseCase, GetPostUseCase getPostUseCase,
                          UpdatePostUseCase updatePostUseCase, DeletePostUseCase deletePostUseCase,
                          TokenPort tokenPort) {
        this.createPostUseCase = createPostUseCase;
        this.getPostUseCase = getPostUseCase;
        this.updatePostUseCase = updatePostUseCase;
        this.deletePostUseCase = deletePostUseCase;
        this.tokenPort = tokenPort;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Long>> createPost(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody @Valid CreatePostRequest request) {
        Long authorId = extractMemberId(authHeader);
        Long postId = createPostUseCase.createPost(request.toCommand(authorId));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(postId));
    }

    @GetMapping("/{postId}")
    public ResponseEntity<ApiResponse<PostResponse>> getPost(@PathVariable Long postId) {
        return ResponseEntity.ok(ApiResponse.ok(PostResponse.from(getPostUseCase.getPost(postId))));
    }

    @GetMapping("/author/{authorId}")
    public ResponseEntity<ApiResponse<List<PostResponse>>> getPostsByAuthor(@PathVariable Long authorId) {
        List<PostResponse> posts = getPostUseCase.getPostsByAuthor(authorId).stream()
                .map(PostResponse::from).toList();
        return ResponseEntity.ok(ApiResponse.ok(posts));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<PostResponse>>> searchPosts(@RequestParam String keyword) {
        List<PostResponse> posts = getPostUseCase.searchPosts(keyword).stream()
                .map(PostResponse::from).toList();
        return ResponseEntity.ok(ApiResponse.ok(posts));
    }

    @GetMapping("/hashtag/{tag}")
    public ResponseEntity<ApiResponse<List<PostResponse>>> getPostsByHashtag(@PathVariable String tag) {
        List<PostResponse> posts = getPostUseCase.getPostsByHashtag(tag).stream()
                .map(PostResponse::from).toList();
        return ResponseEntity.ok(ApiResponse.ok(posts));
    }

    @PutMapping("/{postId}")
    public ResponseEntity<ApiResponse<Void>> updatePost(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long postId,
            @RequestBody @Valid UpdatePostRequest request) {
        Long requesterId = extractMemberId(authHeader);
        updatePostUseCase.updatePost(request.toCommand(postId, requesterId));
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @DeleteMapping("/{postId}")
    public ResponseEntity<ApiResponse<Void>> deletePost(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long postId) {
        Long requesterId = extractMemberId(authHeader);
        deletePostUseCase.deletePost(postId, requesterId);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    private Long extractMemberId(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new IllegalArgumentException("Authorization 헤더가 올바르지 않습니다.");
        }
        return tokenPort.extractMemberId(authHeader.substring(7));
    }
}

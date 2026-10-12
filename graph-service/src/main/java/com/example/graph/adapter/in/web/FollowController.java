package com.example.graph.adapter.in.web;

import com.example.common.response.ApiResponse;
import com.example.graph.adapter.in.web.dto.FollowCountResponse;
import com.example.graph.application.port.in.FollowUseCase;
import com.example.graph.application.port.in.GetFollowUseCase;
import com.example.graph.application.port.out.TokenPort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/follow")
public class FollowController {

    private final FollowUseCase followUseCase;
    private final GetFollowUseCase getFollowUseCase;
    private final TokenPort tokenPort;

    public FollowController(FollowUseCase followUseCase, GetFollowUseCase getFollowUseCase, TokenPort tokenPort) {
        this.followUseCase = followUseCase;
        this.getFollowUseCase = getFollowUseCase;
        this.tokenPort = tokenPort;
    }

    // POST /api/follow/{targetId} → 팔로우
    @PostMapping("/{targetId}")
    public ResponseEntity<ApiResponse<Void>> follow(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long targetId) {
        Long followerId = extractMemberId(authHeader);
        followUseCase.follow(followerId, targetId);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    // DELETE /api/follow/{targetId} → 언팔로우
    @DeleteMapping("/{targetId}")
    public ResponseEntity<ApiResponse<Void>> unfollow(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long targetId) {
        Long followerId = extractMemberId(authHeader);
        followUseCase.unfollow(followerId, targetId);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    // GET /api/follow/{memberId}/followers → 팔로워 목록 (memberId 기준)
    @GetMapping("/{memberId}/followers")
    public ResponseEntity<ApiResponse<List<Long>>> getFollowers(@PathVariable Long memberId) {
        return ResponseEntity.ok(ApiResponse.ok(getFollowUseCase.getFollowers(memberId)));
    }

    // GET /api/follow/{memberId}/followings → 팔로잉 목록
    @GetMapping("/{memberId}/followings")
    public ResponseEntity<ApiResponse<List<Long>>> getFollowings(@PathVariable Long memberId) {
        return ResponseEntity.ok(ApiResponse.ok(getFollowUseCase.getFollowings(memberId)));
    }

    // GET /api/follow/{memberId}/counts → 팔로워/팔로잉 수
    @GetMapping("/{memberId}/counts")
    public ResponseEntity<ApiResponse<FollowCountResponse>> getCounts(@PathVariable Long memberId) {
        FollowCountResponse counts = new FollowCountResponse(
                getFollowUseCase.getFollowerCount(memberId),
                getFollowUseCase.getFollowingCount(memberId)
        );
        return ResponseEntity.ok(ApiResponse.ok(counts));
    }

    // GET /api/follow/{targetId}/status → 내가 팔로우 중인지 여부
    @GetMapping("/{targetId}/status")
    public ResponseEntity<ApiResponse<Boolean>> isFollowing(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long targetId) {
        Long followerId = extractMemberId(authHeader);
        return ResponseEntity.ok(ApiResponse.ok(getFollowUseCase.isFollowing(followerId, targetId)));
    }

    // GET /api/follow/{targetId}/mutual → 맞팔 여부
    @GetMapping("/{targetId}/mutual")
    public ResponseEntity<ApiResponse<Boolean>> isMutual(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long targetId) {
        Long memberId = extractMemberId(authHeader);
        return ResponseEntity.ok(ApiResponse.ok(getFollowUseCase.isMutualFollow(memberId, targetId)));
    }

    private Long extractMemberId(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new IllegalArgumentException("Authorization 헤더가 올바르지 않습니다.");
        }
        return tokenPort.extractMemberId(authHeader.substring(7));
    }
}

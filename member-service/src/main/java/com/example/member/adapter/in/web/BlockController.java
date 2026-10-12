package com.example.member.adapter.in.web;

import com.example.common.response.ApiResponse;
import com.example.member.adapter.in.web.dto.BlockResponse;
import com.example.member.application.port.in.BlockUseCase;
import com.example.member.application.port.out.TokenPort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/members")
public class BlockController {

    private final BlockUseCase blockUseCase;
    private final TokenPort tokenPort;

    public BlockController(BlockUseCase blockUseCase, TokenPort tokenPort) {
        this.blockUseCase = blockUseCase;
        this.tokenPort = tokenPort;
    }

    // POST /api/members/{targetId}/block
    @PostMapping("/{targetId}/block")
    public ResponseEntity<ApiResponse<Void>> block(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long targetId) {
        blockUseCase.block(extractMemberId(authHeader), targetId);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    // DELETE /api/members/{targetId}/block
    @DeleteMapping("/{targetId}/block")
    public ResponseEntity<ApiResponse<Void>> unblock(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long targetId) {
        blockUseCase.unblock(extractMemberId(authHeader), targetId);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    // GET /api/members/me/blocks
    @GetMapping("/me/blocks")
    public ResponseEntity<ApiResponse<List<BlockResponse>>> getMyBlocks(
            @RequestHeader("Authorization") String authHeader) {
        List<BlockResponse> blocks = blockUseCase.getBlocks(extractMemberId(authHeader))
                .stream().map(BlockResponse::from).toList();
        return ResponseEntity.ok(ApiResponse.ok(blocks));
    }

    private Long extractMemberId(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new IllegalArgumentException("Authorization 헤더가 올바르지 않습니다.");
        }
        return tokenPort.extractMemberId(authHeader.substring(7));
    }
}

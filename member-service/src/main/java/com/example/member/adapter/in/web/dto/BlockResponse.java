package com.example.member.adapter.in.web.dto;

import com.example.member.domain.Block;

import java.time.LocalDateTime;

public record BlockResponse(Long blockedId, LocalDateTime createdAt) {

    public static BlockResponse from(Block block) {
        return new BlockResponse(block.getBlockedId(), block.getCreatedAt());
    }
}

package com.example.member.application.port.in;

import com.example.member.domain.Block;

import java.util.List;

public interface BlockUseCase {

    void block(Long blockerId, Long blockedId);

    void unblock(Long blockerId, Long blockedId);

    List<Block> getBlocks(Long blockerId);
}

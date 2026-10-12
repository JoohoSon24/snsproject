package com.example.member.application.service;

import com.example.member.application.port.in.BlockUseCase;
import com.example.member.application.port.out.BlockPort;
import com.example.member.domain.Block;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class BlockService implements BlockUseCase {

    private final BlockPort blockPort;

    public BlockService(BlockPort blockPort) {
        this.blockPort = blockPort;
    }

    @Override
    public void block(Long blockerId, Long blockedId) {
        if (blockPort.findByBlockerIdAndBlockedId(blockerId, blockedId).isPresent()) {
            throw new IllegalArgumentException("이미 차단한 사용자입니다.");
        }
        blockPort.save(Block.of(blockerId, blockedId));
    }

    @Override
    public void unblock(Long blockerId, Long blockedId) {
        Block block = blockPort.findByBlockerIdAndBlockedId(blockerId, blockedId)
                .orElseThrow(() -> new IllegalArgumentException("차단 관계가 존재하지 않습니다."));
        blockPort.delete(block);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Block> getBlocks(Long blockerId) {
        return blockPort.findByBlockerId(blockerId);
    }
}

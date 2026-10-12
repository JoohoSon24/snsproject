package com.example.member.adapter.out.persistence;

import com.example.member.application.port.out.BlockPort;
import com.example.member.domain.Block;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class BlockPersistenceAdapter implements BlockPort {

    private final BlockJpaRepository jpaRepository;

    public BlockPersistenceAdapter(BlockJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Block save(Block block) {
        return jpaRepository.save(block);
    }

    @Override
    public void delete(Block block) {
        jpaRepository.delete(block);
    }

    @Override
    public Optional<Block> findByBlockerIdAndBlockedId(Long blockerId, Long blockedId) {
        return jpaRepository.findByBlockerIdAndBlockedId(blockerId, blockedId);
    }

    @Override
    public List<Block> findByBlockerId(Long blockerId) {
        return jpaRepository.findByBlockerIdOrderByCreatedAtDesc(blockerId);
    }
}

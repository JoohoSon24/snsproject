package com.example.member.application.port.out;

import com.example.member.domain.Block;

import java.util.List;
import java.util.Optional;

public interface BlockPort {

    Block save(Block block);

    void delete(Block block);

    Optional<Block> findByBlockerIdAndBlockedId(Long blockerId, Long blockedId);

    List<Block> findByBlockerId(Long blockerId);
}

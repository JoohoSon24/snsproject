package com.example.member.domain;

import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(
    name = "blocks",
    uniqueConstraints = @UniqueConstraint(columnNames = {"blocker_id", "blocked_id"})
)
@EntityListeners(AuditingEntityListener.class)
public class Block {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "blocker_id", nullable = false)
    private Long blockerId;

    @Column(name = "blocked_id", nullable = false)
    private Long blockedId;

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdAt;

    protected Block() {}

    public static Block of(Long blockerId, Long blockedId) {
        if (blockerId.equals(blockedId)) {
            throw new IllegalArgumentException("자기 자신을 차단할 수 없습니다.");
        }
        Block block = new Block();
        block.blockerId = blockerId;
        block.blockedId = blockedId;
        return block;
    }

    public Long getId()                 { return id; }
    public Long getBlockerId()          { return blockerId; }
    public Long getBlockedId()          { return blockedId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}

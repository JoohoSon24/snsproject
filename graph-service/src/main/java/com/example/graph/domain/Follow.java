package com.example.graph.domain;

import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(
    name = "follows",
    uniqueConstraints = @UniqueConstraint(columnNames = {"follower_id", "followee_id"})
)
@EntityListeners(AuditingEntityListener.class)
public class Follow {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "follower_id", nullable = false)
    private Long followerId;

    @Column(name = "followee_id", nullable = false)
    private Long followeeId;

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdAt;

    protected Follow() {}

    public static Follow of(Long followerId, Long followeeId) {
        if (followerId.equals(followeeId)) {
            throw new IllegalArgumentException("자기 자신을 팔로우할 수 없습니다.");
        }
        Follow follow = new Follow();
        follow.followerId = followerId;
        follow.followeeId = followeeId;
        return follow;
    }

    public Long getId()                  { return id; }
    public Long getFollowerId()          { return followerId; }
    public Long getFolloweeId()          { return followeeId; }
    public LocalDateTime getCreatedAt()  { return createdAt; }
}

package com.example.post.domain;

import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(
    name = "likes",
    uniqueConstraints = @UniqueConstraint(columnNames = {"post_id", "member_id"})
)
@EntityListeners(AuditingEntityListener.class)
public class Like {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "post_id", nullable = false)
    private Long postId;

    @Column(name = "member_id", nullable = false)
    private Long memberId;

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdAt;

    protected Like() {}

    public static Like of(Long postId, Long memberId) {
        Like like = new Like();
        like.postId = postId;
        like.memberId = memberId;
        return like;
    }

    public Long getId()                  { return id; }
    public Long getPostId()              { return postId; }
    public Long getMemberId()            { return memberId; }
    public LocalDateTime getCreatedAt()  { return createdAt; }
}

package com.example.post.domain;

import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(
    name = "bookmarks",
    uniqueConstraints = @UniqueConstraint(columnNames = {"post_id", "member_id"})
)
@EntityListeners(AuditingEntityListener.class)
public class Bookmark {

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

    protected Bookmark() {}

    public static Bookmark of(Long postId, Long memberId) {
        Bookmark bookmark = new Bookmark();
        bookmark.postId = postId;
        bookmark.memberId = memberId;
        return bookmark;
    }

    public Long getId()                  { return id; }
    public Long getPostId()              { return postId; }
    public Long getMemberId()            { return memberId; }
    public LocalDateTime getCreatedAt()  { return createdAt; }
}

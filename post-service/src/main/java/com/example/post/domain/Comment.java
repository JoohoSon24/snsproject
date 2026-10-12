package com.example.post.domain;

import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "comments")
@EntityListeners(AuditingEntityListener.class)
public class Comment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long postId;

    @Column(nullable = false)
    private Long authorId;

    // null이면 최상위 댓글, 값이 있으면 대댓글
    @Column
    private Long parentId;

    @Column(nullable = false, length = 500)
    private String content;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PostStatus status;

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    protected Comment() {}

    public static Comment create(Long postId, Long authorId, Long parentId, String content) {
        Comment comment = new Comment();
        comment.postId = postId;
        comment.authorId = authorId;
        comment.parentId = parentId;
        comment.content = content;
        comment.status = PostStatus.ACTIVE;
        return comment;
    }

    public void update(String content) {
        this.content = content;
    }

    public void delete() {
        this.status = PostStatus.DELETED;
    }

    public boolean isOwnedBy(Long memberId) {
        return this.authorId.equals(memberId);
    }

    public Long getId()                  { return id; }
    public Long getPostId()              { return postId; }
    public Long getAuthorId()            { return authorId; }
    public Long getParentId()            { return parentId; }
    public String getContent()           { return content; }
    public PostStatus getStatus()        { return status; }
    public LocalDateTime getCreatedAt()  { return createdAt; }
    public LocalDateTime getUpdatedAt()  { return updatedAt; }
}

package com.example.post.domain;

import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "posts")
@EntityListeners(AuditingEntityListener.class)
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long authorId;

    @Column(nullable = false, length = 2000)
    private String content;

    @ElementCollection
    @CollectionTable(name = "post_hashtags", joinColumns = @JoinColumn(name = "post_id"))
    @Column(name = "tag", length = 50)
    private List<String> hashtags = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PostStatus status;

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    protected Post() {}

    public static Post create(Long authorId, String content, List<String> hashtags) {
        Post post = new Post();
        post.authorId = authorId;
        post.content = content;
        post.hashtags = hashtags != null ? hashtags : new ArrayList<>();
        post.status = PostStatus.ACTIVE;
        return post;
    }

    public void update(String content, List<String> hashtags) {
        this.content = content;
        this.hashtags = hashtags != null ? hashtags : new ArrayList<>();
    }

    public void delete() {
        this.status = PostStatus.DELETED;
    }

    public boolean isOwnedBy(Long memberId) {
        return this.authorId.equals(memberId);
    }

    public Long getId()                  { return id; }
    public Long getAuthorId()            { return authorId; }
    public String getContent()           { return content; }
    public List<String> getHashtags()    { return hashtags; }
    public PostStatus getStatus()        { return status; }
    public LocalDateTime getCreatedAt()  { return createdAt; }
    public LocalDateTime getUpdatedAt()  { return updatedAt; }
}

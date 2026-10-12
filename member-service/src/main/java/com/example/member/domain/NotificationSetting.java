package com.example.member.domain;

import jakarta.persistence.*;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Entity
@Table(name = "notification_settings")
@EntityListeners(AuditingEntityListener.class)
public class NotificationSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long memberId;

    @Column(nullable = false)
    private boolean likeEnabled = true;

    @Column(nullable = false)
    private boolean commentEnabled = true;

    @Column(nullable = false)
    private boolean followEnabled = true;

    protected NotificationSetting() {}

    public static NotificationSetting defaultFor(Long memberId) {
        NotificationSetting s = new NotificationSetting();
        s.memberId = memberId;
        return s;
    }

    public void update(boolean likeEnabled, boolean commentEnabled, boolean followEnabled) {
        this.likeEnabled = likeEnabled;
        this.commentEnabled = commentEnabled;
        this.followEnabled = followEnabled;
    }

    public Long getId()              { return id; }
    public Long getMemberId()        { return memberId; }
    public boolean isLikeEnabled()   { return likeEnabled; }
    public boolean isCommentEnabled(){ return commentEnabled; }
    public boolean isFollowEnabled() { return followEnabled; }
}

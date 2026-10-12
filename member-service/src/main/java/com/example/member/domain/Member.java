package com.example.member.domain;

import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "members")
@EntityListeners(AuditingEntityListener.class)
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false, unique = true, length = 30)
    private String nickname;

    @Column(length = 300)
    private String profileImageUrl;

    @Column(length = 150)
    private String bio;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MemberStatus status;

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdAt;

    protected Member() {}

    public static Member create(String email, String encodedPassword, String nickname) {
        Member member = new Member();
        member.email = email;
        member.password = encodedPassword;
        member.nickname = nickname;
        member.status = MemberStatus.ACTIVE;
        return member;
    }

    public void updateProfile(String nickname, String profileImageUrl, String bio) {
        this.nickname = nickname;
        this.profileImageUrl = profileImageUrl;
        this.bio = bio;
    }

    public void changePassword(String encodedNewPassword) {
        this.password = encodedNewPassword;
    }

    public void withdraw() {
        this.status = MemberStatus.WITHDRAWN;
    }

    public Long getId()                   { return id; }
    public String getEmail()              { return email; }
    public String getPassword()           { return password; }
    public String getNickname()           { return nickname; }
    public String getProfileImageUrl()    { return profileImageUrl; }
    public String getBio()                { return bio; }
    public MemberStatus getStatus()       { return status; }
    public LocalDateTime getCreatedAt()   { return createdAt; }
}

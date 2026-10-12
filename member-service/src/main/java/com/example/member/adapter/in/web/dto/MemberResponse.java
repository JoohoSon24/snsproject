package com.example.member.adapter.in.web.dto;

import com.example.member.domain.Member;

import java.time.LocalDateTime;

public record MemberResponse(
        Long id,
        String email,
        String nickname,
        String profileImageUrl,
        String bio,
        String status,
        LocalDateTime createdAt
) {
    public static MemberResponse from(Member member) {
        return new MemberResponse(
                member.getId(),
                member.getEmail(),
                member.getNickname(),
                member.getProfileImageUrl(),
                member.getBio(),
                member.getStatus().name(),
                member.getCreatedAt()
        );
    }
}

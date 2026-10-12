package com.example.member.application.port.out;

import com.example.member.domain.Member;

import java.util.Optional;

public interface MemberPort {

    Member save(Member member);

    Optional<Member> findById(Long id);

    Optional<Member> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByNickname(String nickname);
}

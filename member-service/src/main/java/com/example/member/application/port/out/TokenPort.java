package com.example.member.application.port.out;

public interface TokenPort {

    String generate(Long memberId);

    Long extractMemberId(String token);
}

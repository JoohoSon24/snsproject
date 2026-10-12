package com.example.member.application.port.in;

public interface UpdateProfileUseCase {

    void updateProfile(UpdateProfileCommand command);

    record UpdateProfileCommand(Long memberId, String nickname, String profileImageUrl, String bio) {}
}

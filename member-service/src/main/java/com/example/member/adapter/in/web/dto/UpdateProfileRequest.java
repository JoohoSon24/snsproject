package com.example.member.adapter.in.web.dto;

import com.example.member.application.port.in.UpdateProfileUseCase.UpdateProfileCommand;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
        @NotBlank
        @Size(min = 2, max = 20, message = "닉네임은 2~20자여야 합니다.")
        String nickname,

        String profileImageUrl,

        @Size(max = 150, message = "자기소개는 150자 이하여야 합니다.")
        String bio
) {
    public UpdateProfileCommand toCommand(Long memberId) {
        return new UpdateProfileCommand(memberId, nickname, profileImageUrl, bio);
    }
}

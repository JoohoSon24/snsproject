package com.example.member.adapter.in.web.dto;

import com.example.member.application.port.in.ChangePasswordUseCase.ChangePasswordCommand;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequest(
        @NotBlank
        String currentPassword,

        @NotBlank
        @Size(min = 8, message = "비밀번호는 8자 이상이어야 합니다.")
        String newPassword
) {
    public ChangePasswordCommand toCommand(Long memberId) {
        return new ChangePasswordCommand(memberId, currentPassword, newPassword);
    }
}

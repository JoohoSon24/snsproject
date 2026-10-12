package com.example.member.adapter.in.web.dto;

import com.example.member.application.port.in.SignUpUseCase.SignUpCommand;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SignUpRequest(
        @Email(message = "이메일 형식이 올바르지 않습니다.")
        @NotBlank
        String email,

        @NotBlank
        @Size(min = 8, message = "비밀번호는 8자 이상이어야 합니다.")
        String password,

        @NotBlank
        @Size(min = 2, max = 20, message = "닉네임은 2~20자여야 합니다.")
        String nickname
) {
    public SignUpCommand toCommand() {
        return new SignUpCommand(email, password, nickname);
    }
}

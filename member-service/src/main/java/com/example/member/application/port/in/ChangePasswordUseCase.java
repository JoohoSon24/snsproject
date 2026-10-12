package com.example.member.application.port.in;

public interface ChangePasswordUseCase {

    void changePassword(ChangePasswordCommand command);

    record ChangePasswordCommand(Long memberId, String currentPassword, String newPassword) {}
}

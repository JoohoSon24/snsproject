package com.example.member.application.port.in;

public interface SignUpUseCase {

    Long signUp(SignUpCommand command);

    record SignUpCommand(String email, String password, String nickname) {}
}

package com.example.member.application.port.in;

public interface LoginUseCase {

    String login(LoginCommand command);

    record LoginCommand(String email, String password) {}
}

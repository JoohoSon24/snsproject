package com.example.graph.application.port.in;

public interface FollowUseCase {

    void follow(Long followerId, Long followeeId);

    void unfollow(Long followerId, Long followeeId);
}

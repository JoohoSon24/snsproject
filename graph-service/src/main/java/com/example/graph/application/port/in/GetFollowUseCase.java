package com.example.graph.application.port.in;

import java.util.List;

public interface GetFollowUseCase {

    List<Long> getFollowers(Long memberId);

    List<Long> getFollowings(Long memberId);

    long getFollowerCount(Long memberId);

    long getFollowingCount(Long memberId);

    boolean isFollowing(Long followerId, Long followeeId);

    boolean isMutualFollow(Long memberA, Long memberB);
}

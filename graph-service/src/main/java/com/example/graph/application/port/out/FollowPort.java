package com.example.graph.application.port.out;

import com.example.graph.domain.Follow;

import java.util.List;
import java.util.Optional;

public interface FollowPort {

    Follow save(Follow follow);

    void delete(Follow follow);

    Optional<Follow> findByFollowerIdAndFolloweeId(Long followerId, Long followeeId);

    List<Long> findFollowerIds(Long followeeId);

    List<Long> findFollowingIds(Long followerId);

    long countFollowers(Long followeeId);

    long countFollowings(Long followerId);
}

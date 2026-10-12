package com.example.graph.application.service;

import com.example.graph.application.port.in.FollowUseCase;
import com.example.graph.application.port.in.GetFollowUseCase;
import com.example.graph.application.port.out.FollowPort;
import com.example.graph.domain.Follow;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class FollowService implements FollowUseCase, GetFollowUseCase {

    private final FollowPort followPort;

    public FollowService(FollowPort followPort) {
        this.followPort = followPort;
    }

    @Override
    public void follow(Long followerId, Long followeeId) {
        if (followPort.findByFollowerIdAndFolloweeId(followerId, followeeId).isPresent()) {
            throw new IllegalArgumentException("이미 팔로우 중인 사용자입니다.");
        }
        followPort.save(Follow.of(followerId, followeeId));
    }

    @Override
    public void unfollow(Long followerId, Long followeeId) {
        Follow follow = followPort.findByFollowerIdAndFolloweeId(followerId, followeeId)
                .orElseThrow(() -> new IllegalArgumentException("팔로우 관계가 존재하지 않습니다."));
        followPort.delete(follow);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Long> getFollowers(Long memberId) {
        return followPort.findFollowerIds(memberId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Long> getFollowings(Long memberId) {
        return followPort.findFollowingIds(memberId);
    }

    @Override
    @Transactional(readOnly = true)
    public long getFollowerCount(Long memberId) {
        return followPort.countFollowers(memberId);
    }

    @Override
    @Transactional(readOnly = true)
    public long getFollowingCount(Long memberId) {
        return followPort.countFollowings(memberId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isFollowing(Long followerId, Long followeeId) {
        return followPort.findByFollowerIdAndFolloweeId(followerId, followeeId).isPresent();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isMutualFollow(Long memberA, Long memberB) {
        return followPort.findByFollowerIdAndFolloweeId(memberA, memberB).isPresent()
                && followPort.findByFollowerIdAndFolloweeId(memberB, memberA).isPresent();
    }
}

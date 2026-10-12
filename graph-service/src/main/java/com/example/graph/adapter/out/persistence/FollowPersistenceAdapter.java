package com.example.graph.adapter.out.persistence;

import com.example.graph.application.port.out.FollowPort;
import com.example.graph.domain.Follow;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class FollowPersistenceAdapter implements FollowPort {

    private final FollowJpaRepository jpaRepository;

    public FollowPersistenceAdapter(FollowJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Follow save(Follow follow) {
        return jpaRepository.save(follow);
    }

    @Override
    public void delete(Follow follow) {
        jpaRepository.delete(follow);
    }

    @Override
    public Optional<Follow> findByFollowerIdAndFolloweeId(Long followerId, Long followeeId) {
        return jpaRepository.findByFollowerIdAndFolloweeId(followerId, followeeId);
    }

    @Override
    public List<Long> findFollowerIds(Long followeeId) {
        return jpaRepository.findFollowerIds(followeeId);
    }

    @Override
    public List<Long> findFollowingIds(Long followerId) {
        return jpaRepository.findFollowingIds(followerId);
    }

    @Override
    public long countFollowers(Long followeeId) {
        return jpaRepository.countByFolloweeId(followeeId);
    }

    @Override
    public long countFollowings(Long followerId) {
        return jpaRepository.countByFollowerId(followerId);
    }
}

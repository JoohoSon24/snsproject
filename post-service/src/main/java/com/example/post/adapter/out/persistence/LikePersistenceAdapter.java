package com.example.post.adapter.out.persistence;

import com.example.post.application.port.out.LikePort;
import com.example.post.domain.Like;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class LikePersistenceAdapter implements LikePort {

    private final LikeJpaRepository jpaRepository;

    public LikePersistenceAdapter(LikeJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Like save(Like like) {
        return jpaRepository.save(like);
    }

    @Override
    public void delete(Like like) {
        jpaRepository.delete(like);
    }

    @Override
    public Optional<Like> findByPostIdAndMemberId(Long postId, Long memberId) {
        return jpaRepository.findByPostIdAndMemberId(postId, memberId);
    }

    @Override
    public long countByPostId(Long postId) {
        return jpaRepository.countByPostId(postId);
    }
}

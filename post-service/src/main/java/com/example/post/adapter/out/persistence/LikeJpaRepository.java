package com.example.post.adapter.out.persistence;

import com.example.post.domain.Like;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

interface LikeJpaRepository extends JpaRepository<Like, Long> {

    Optional<Like> findByPostIdAndMemberId(Long postId, Long memberId);

    long countByPostId(Long postId);
}

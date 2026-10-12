package com.example.graph.adapter.out.persistence;

import com.example.graph.domain.Follow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

interface FollowJpaRepository extends JpaRepository<Follow, Long> {

    Optional<Follow> findByFollowerIdAndFolloweeId(Long followerId, Long followeeId);

    @Query("SELECT f.followerId FROM Follow f WHERE f.followeeId = :followeeId ORDER BY f.createdAt DESC")
    List<Long> findFollowerIds(@Param("followeeId") Long followeeId);

    @Query("SELECT f.followeeId FROM Follow f WHERE f.followerId = :followerId ORDER BY f.createdAt DESC")
    List<Long> findFollowingIds(@Param("followerId") Long followerId);

    long countByFolloweeId(Long followeeId);

    long countByFollowerId(Long followerId);
}

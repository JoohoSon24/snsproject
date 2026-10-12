package com.example.post.adapter.out.persistence;

import com.example.post.domain.Bookmark;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

interface BookmarkJpaRepository extends JpaRepository<Bookmark, Long> {

    Optional<Bookmark> findByPostIdAndMemberId(Long postId, Long memberId);

    @Query("SELECT b.postId FROM Bookmark b WHERE b.memberId = :memberId ORDER BY b.createdAt DESC")
    List<Long> findPostIdsByMemberId(@Param("memberId") Long memberId);
}

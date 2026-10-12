package com.example.post.adapter.out.persistence;

import com.example.post.domain.Post;
import com.example.post.domain.PostStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

interface PostJpaRepository extends JpaRepository<Post, Long> {

    Optional<Post> findByIdAndStatus(Long id, PostStatus status);

    List<Post> findByAuthorIdAndStatus(Long authorId, PostStatus status);

    @Query("SELECT DISTINCT p FROM Post p JOIN p.hashtags h WHERE h = :tag AND p.status = 'ACTIVE'")
    List<Post> findByHashtag(@Param("tag") String tag);

    @Query("SELECT p FROM Post p WHERE p.content LIKE %:keyword% AND p.status = 'ACTIVE'")
    List<Post> searchByKeyword(@Param("keyword") String keyword);
}

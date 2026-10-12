package com.example.post.adapter.out.persistence;

import com.example.post.application.port.out.BookmarkPort;
import com.example.post.domain.Bookmark;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class BookmarkPersistenceAdapter implements BookmarkPort {

    private final BookmarkJpaRepository jpaRepository;

    public BookmarkPersistenceAdapter(BookmarkJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Bookmark save(Bookmark bookmark) {
        return jpaRepository.save(bookmark);
    }

    @Override
    public void delete(Bookmark bookmark) {
        jpaRepository.delete(bookmark);
    }

    @Override
    public Optional<Bookmark> findByPostIdAndMemberId(Long postId, Long memberId) {
        return jpaRepository.findByPostIdAndMemberId(postId, memberId);
    }

    @Override
    public List<Long> findPostIdsByMemberId(Long memberId) {
        return jpaRepository.findPostIdsByMemberId(memberId);
    }
}

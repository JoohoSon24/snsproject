package com.example.post.application.port.out;

import com.example.post.domain.Bookmark;

import java.util.List;
import java.util.Optional;

public interface BookmarkPort {

    Bookmark save(Bookmark bookmark);

    void delete(Bookmark bookmark);

    Optional<Bookmark> findByPostIdAndMemberId(Long postId, Long memberId);

    List<Long> findPostIdsByMemberId(Long memberId);
}

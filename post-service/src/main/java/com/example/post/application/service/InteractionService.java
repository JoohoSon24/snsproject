package com.example.post.application.service;

import com.example.post.application.port.in.BookmarkUseCase;
import com.example.post.application.port.in.LikeUseCase;
import com.example.post.application.port.out.BookmarkPort;
import com.example.post.application.port.out.LikePort;
import com.example.post.application.port.out.PostPort;
import com.example.post.domain.Bookmark;
import com.example.post.domain.Like;
import com.example.post.domain.Post;
import com.example.post.domain.PostStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class InteractionService implements LikeUseCase, BookmarkUseCase {

    private final LikePort likePort;
    private final BookmarkPort bookmarkPort;
    private final PostPort postPort;

    public InteractionService(LikePort likePort, BookmarkPort bookmarkPort, PostPort postPort) {
        this.likePort = likePort;
        this.bookmarkPort = bookmarkPort;
        this.postPort = postPort;
    }

    @Override
    public void toggleLike(Long postId, Long memberId) {
        Optional<Like> existing = likePort.findByPostIdAndMemberId(postId, memberId);
        if (existing.isPresent()) {
            likePort.delete(existing.get());
        } else {
            likePort.save(Like.of(postId, memberId));
        }
    }

    @Override
    @Transactional(readOnly = true)
    public long getLikeCount(Long postId) {
        return likePort.countByPostId(postId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isLiked(Long postId, Long memberId) {
        return likePort.findByPostIdAndMemberId(postId, memberId).isPresent();
    }

    @Override
    public void toggleBookmark(Long postId, Long memberId) {
        Optional<Bookmark> existing = bookmarkPort.findByPostIdAndMemberId(postId, memberId);
        if (existing.isPresent()) {
            bookmarkPort.delete(existing.get());
        } else {
            bookmarkPort.save(Bookmark.of(postId, memberId));
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<Post> getBookmarkedPosts(Long memberId) {
        List<Long> postIds = bookmarkPort.findPostIdsByMemberId(memberId);
        return postIds.stream()
                .map(postPort::findActiveById)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isBookmarked(Long postId, Long memberId) {
        return bookmarkPort.findByPostIdAndMemberId(postId, memberId).isPresent();
    }
}

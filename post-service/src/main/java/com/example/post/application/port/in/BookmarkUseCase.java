package com.example.post.application.port.in;

import com.example.post.domain.Post;

import java.util.List;

public interface BookmarkUseCase {

    void toggleBookmark(Long postId, Long memberId);

    List<Post> getBookmarkedPosts(Long memberId);

    boolean isBookmarked(Long postId, Long memberId);
}

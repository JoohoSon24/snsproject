package com.example.post.application.port.in;

import com.example.post.domain.Post;

import java.util.List;

public interface GetPostUseCase {

    Post getPost(Long postId);

    List<Post> getPostsByAuthor(Long authorId);

    List<Post> getPostsByHashtag(String hashtag);

    List<Post> searchPosts(String keyword);
}

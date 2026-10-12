package com.example.post.application.port.out;

import com.example.post.domain.Post;
import com.example.post.domain.PostStatus;

import java.util.List;
import java.util.Optional;

public interface PostPort {

    Post save(Post post);

    Optional<Post> findById(Long id);

    Optional<Post> findActiveById(Long id);

    List<Post> findByAuthorIdAndStatus(Long authorId, PostStatus status);

    List<Post> findByHashtag(String hashtag);

    List<Post> searchByKeyword(String keyword);
}

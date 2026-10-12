package com.example.post.adapter.out.persistence;

import com.example.post.application.port.out.PostPort;
import com.example.post.domain.Post;
import com.example.post.domain.PostStatus;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class PostPersistenceAdapter implements PostPort {

    private final PostJpaRepository jpaRepository;

    public PostPersistenceAdapter(PostJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Post save(Post post) {
        return jpaRepository.save(post);
    }

    @Override
    public Optional<Post> findById(Long id) {
        return jpaRepository.findById(id);
    }

    @Override
    public Optional<Post> findActiveById(Long id) {
        return jpaRepository.findByIdAndStatus(id, PostStatus.ACTIVE);
    }

    @Override
    public List<Post> findByAuthorIdAndStatus(Long authorId, PostStatus status) {
        return jpaRepository.findByAuthorIdAndStatus(authorId, status);
    }

    @Override
    public List<Post> findByHashtag(String hashtag) {
        return jpaRepository.findByHashtag(hashtag);
    }

    @Override
    public List<Post> searchByKeyword(String keyword) {
        return jpaRepository.searchByKeyword(keyword);
    }
}

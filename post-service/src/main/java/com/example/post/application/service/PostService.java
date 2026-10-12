package com.example.post.application.service;

import com.example.post.application.port.in.CreatePostUseCase;
import com.example.post.application.port.in.DeletePostUseCase;
import com.example.post.application.port.in.GetPostUseCase;
import com.example.post.application.port.in.UpdatePostUseCase;
import com.example.post.application.port.out.PostPort;
import com.example.post.domain.Post;
import com.example.post.domain.PostStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class PostService implements CreatePostUseCase, GetPostUseCase, UpdatePostUseCase, DeletePostUseCase {

    private final PostPort postPort;

    public PostService(PostPort postPort) {
        this.postPort = postPort;
    }

    @Override
    public Long createPost(CreatePostCommand command) {
        Post post = Post.create(command.authorId(), command.content(), command.hashtags());
        return postPort.save(post).getId();
    }

    @Override
    @Transactional(readOnly = true)
    public Post getPost(Long postId) {
        return postPort.findActiveById(postId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 게시물입니다."));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Post> getPostsByAuthor(Long authorId) {
        return postPort.findByAuthorIdAndStatus(authorId, PostStatus.ACTIVE);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Post> getPostsByHashtag(String hashtag) {
        return postPort.findByHashtag(hashtag);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Post> searchPosts(String keyword) {
        return postPort.searchByKeyword(keyword);
    }

    @Override
    public void updatePost(UpdatePostCommand command) {
        Post post = postPort.findActiveById(command.postId())
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 게시물입니다."));
        if (!post.isOwnedBy(command.requesterId())) {
            throw new IllegalArgumentException("수정 권한이 없습니다.");
        }
        post.update(command.content(), command.hashtags());
    }

    @Override
    public void deletePost(Long postId, Long requesterId) {
        Post post = postPort.findActiveById(postId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 게시물입니다."));
        if (!post.isOwnedBy(requesterId)) {
            throw new IllegalArgumentException("삭제 권한이 없습니다.");
        }
        post.delete();
    }
}

package com.example.post;

import com.example.post.application.port.in.CreatePostUseCase.CreatePostCommand;
import com.example.post.application.port.in.UpdatePostUseCase.UpdatePostCommand;
import com.example.post.application.port.out.PostPort;
import com.example.post.application.service.PostService;
import com.example.post.domain.Post;
import com.example.post.domain.PostStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class PostServiceTest {

    @Mock PostPort postPort;
    @InjectMocks PostService postService;

    @Test
    @DisplayName("게시물 작성 시 save가 호출된다")
    void createPost_success_callsSave() {
        given(postPort.save(any())).willAnswer(inv -> inv.getArgument(0));

        postService.createPost(new CreatePostCommand(1L, "내용입니다", List.of("spring")));

        verify(postPort).save(any(Post.class));
    }

    @Test
    @DisplayName("존재하지 않는 게시물 조회 시 예외가 발생한다")
    void getPost_notFound_throws() {
        given(postPort.findActiveById(99L)).willReturn(Optional.empty());

        assertThatThrownBy(() -> postService.getPost(99L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("존재하지 않는 게시물");
    }

    @Test
    @DisplayName("본인 게시물이 아닌 경우 수정 시 예외가 발생한다")
    void updatePost_notOwner_throws() {
        Post post = Post.create(1L, "원본 내용", List.of());
        given(postPort.findActiveById(1L)).willReturn(Optional.of(post));

        assertThatThrownBy(() ->
                postService.updatePost(new UpdatePostCommand(1L, 2L, "수정 내용", List.of())))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("수정 권한");
    }

    @Test
    @DisplayName("본인 게시물이 아닌 경우 삭제 시 예외가 발생한다")
    void deletePost_notOwner_throws() {
        Post post = Post.create(1L, "내용", List.of());
        given(postPort.findActiveById(1L)).willReturn(Optional.of(post));

        assertThatThrownBy(() -> postService.deletePost(1L, 2L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("삭제 권한");
    }

    @Test
    @DisplayName("게시물 삭제 시 상태가 DELETED로 변경된다")
    void deletePost_success_statusDeleted() {
        Post post = Post.create(1L, "내용", List.of());
        given(postPort.findActiveById(1L)).willReturn(Optional.of(post));

        postService.deletePost(1L, 1L);

        assertThat(post.getStatus()).isEqualTo(PostStatus.DELETED);
    }
}

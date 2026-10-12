package com.example.graph;

import com.example.graph.application.port.out.FollowPort;
import com.example.graph.application.service.FollowService;
import com.example.graph.domain.Follow;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class FollowServiceTest {

    @Mock FollowPort followPort;
    @InjectMocks FollowService followService;

    @Test
    @DisplayName("자기 자신을 팔로우하면 예외가 발생한다")
    void follow_self_throws() {
        assertThatThrownBy(() -> followService.follow(1L, 1L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("자기 자신");
    }

    @Test
    @DisplayName("이미 팔로우 중인 경우 예외가 발생한다")
    void follow_duplicate_throws() {
        given(followPort.findByFollowerIdAndFolloweeId(1L, 2L))
                .willReturn(Optional.of(Follow.of(1L, 2L)));

        assertThatThrownBy(() -> followService.follow(1L, 2L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("이미 팔로우");
    }

    @Test
    @DisplayName("정상 팔로우 시 save가 호출된다")
    void follow_success_callsSave() {
        given(followPort.findByFollowerIdAndFolloweeId(1L, 2L)).willReturn(Optional.empty());
        given(followPort.save(any())).willAnswer(inv -> inv.getArgument(0));

        followService.follow(1L, 2L);

        verify(followPort).save(any(Follow.class));
    }

    @Test
    @DisplayName("팔로우 관계가 없을 때 언팔로우하면 예외가 발생한다")
    void unfollow_notExists_throws() {
        given(followPort.findByFollowerIdAndFolloweeId(1L, 2L)).willReturn(Optional.empty());

        assertThatThrownBy(() -> followService.unfollow(1L, 2L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("팔로우 관계");
    }

    @Test
    @DisplayName("맞팔 여부는 양방향 팔로우가 모두 있어야 true다")
    void isMutualFollow_onlyOneWay_returnsFalse() {
        given(followPort.findByFollowerIdAndFolloweeId(1L, 2L))
                .willReturn(Optional.of(Follow.of(1L, 2L)));
        given(followPort.findByFollowerIdAndFolloweeId(2L, 1L))
                .willReturn(Optional.empty());

        boolean result = followService.isMutualFollow(1L, 2L);

        org.assertj.core.api.Assertions.assertThat(result).isFalse();
    }
}

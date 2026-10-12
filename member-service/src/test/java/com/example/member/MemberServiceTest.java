package com.example.member;

import com.example.member.application.port.in.ChangePasswordUseCase.ChangePasswordCommand;
import com.example.member.application.port.in.LoginUseCase.LoginCommand;
import com.example.member.application.port.in.SignUpUseCase.SignUpCommand;
import com.example.member.application.port.in.UpdateProfileUseCase.UpdateProfileCommand;
import com.example.member.application.port.out.MemberPort;
import com.example.member.application.port.out.TokenPort;
import com.example.member.application.service.MemberService;
import com.example.member.domain.Member;
import com.example.member.domain.MemberStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class MemberServiceTest {

    @Mock MemberPort memberPort;
    @Mock TokenPort tokenPort;
    @Mock PasswordEncoder passwordEncoder;

    @InjectMocks MemberService memberService;

    // ── signUp ────────────────────────────────────────────

    @Test
    @DisplayName("이미 사용 중인 이메일로 가입하면 예외가 발생한다")
    void signUp_duplicateEmail_throws() {
        given(memberPort.existsByEmail("dup@test.com")).willReturn(true);

        assertThatThrownBy(() ->
                memberService.signUp(new SignUpCommand("dup@test.com", "pass1234!", "nick")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("이메일");
    }

    @Test
    @DisplayName("이미 사용 중인 닉네임으로 가입하면 예외가 발생한다")
    void signUp_duplicateNickname_throws() {
        given(memberPort.existsByEmail("new@test.com")).willReturn(false);
        given(memberPort.existsByNickname("taken")).willReturn(true);

        assertThatThrownBy(() ->
                memberService.signUp(new SignUpCommand("new@test.com", "pass1234!", "taken")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("닉네임");
    }

    @Test
    @DisplayName("정상 회원가입 시 save가 호출된다")
    void signUp_success_callsSave() {
        given(memberPort.existsByEmail(any())).willReturn(false);
        given(memberPort.existsByNickname(any())).willReturn(false);
        given(passwordEncoder.encode(any())).willReturn("encoded");
        given(memberPort.save(any())).willAnswer(inv -> inv.getArgument(0));

        memberService.signUp(new SignUpCommand("new@test.com", "pass1234!", "nick"));

        verify(memberPort).save(any(Member.class));
    }

    // ── login ─────────────────────────────────────────────

    @Test
    @DisplayName("존재하지 않는 이메일로 로그인하면 예외가 발생한다")
    void login_emailNotFound_throws() {
        given(memberPort.findByEmail("none@test.com")).willReturn(Optional.empty());

        assertThatThrownBy(() ->
                memberService.login(new LoginCommand("none@test.com", "pass")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("비밀번호가 틀리면 예외가 발생한다")
    void login_wrongPassword_throws() {
        Member member = Member.create("u@test.com", "encoded", "nick");
        given(memberPort.findByEmail("u@test.com")).willReturn(Optional.of(member));
        given(passwordEncoder.matches("wrong", "encoded")).willReturn(false);

        assertThatThrownBy(() ->
                memberService.login(new LoginCommand("u@test.com", "wrong")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // ── updateProfile ──────────────────────────────────────

    @Test
    @DisplayName("다른 사람이 쓰는 닉네임으로 변경하면 예외가 발생한다")
    void updateProfile_duplicateNickname_throws() {
        Member member = Member.create("u@test.com", "encoded", "oldNick");
        given(memberPort.findById(1L)).willReturn(Optional.of(member));
        given(memberPort.existsByNickname("taken")).willReturn(true);

        assertThatThrownBy(() ->
                memberService.updateProfile(new UpdateProfileCommand(1L, "taken", null, null)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("닉네임");
    }

    @Test
    @DisplayName("현재 닉네임과 동일하면 중복 확인 없이 성공한다")
    void updateProfile_sameNickname_success() {
        Member member = Member.create("u@test.com", "encoded", "nick");
        given(memberPort.findById(1L)).willReturn(Optional.of(member));

        memberService.updateProfile(new UpdateProfileCommand(1L, "nick", "https://img.url", "자기소개"));

        assertThat(member.getBio()).isEqualTo("자기소개");
    }

    // ── changePassword ─────────────────────────────────────

    @Test
    @DisplayName("현재 비밀번호가 틀리면 변경에 실패한다")
    void changePassword_wrongCurrent_throws() {
        Member member = Member.create("u@test.com", "encoded", "nick");
        given(memberPort.findById(1L)).willReturn(Optional.of(member));
        given(passwordEncoder.matches("wrong", "encoded")).willReturn(false);

        assertThatThrownBy(() ->
                memberService.changePassword(new ChangePasswordCommand(1L, "wrong", "newPass1!")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("현재 비밀번호");
    }

    // ── withdraw ───────────────────────────────────────────

    @Test
    @DisplayName("회원 탈퇴 시 상태가 WITHDRAWN으로 변경된다")
    void withdraw_success_statusWithdrawn() {
        Member member = Member.create("u@test.com", "encoded", "nick");
        given(memberPort.findById(1L)).willReturn(Optional.of(member));

        memberService.withdraw(1L);

        assertThat(member.getStatus()).isEqualTo(MemberStatus.WITHDRAWN);
    }
}

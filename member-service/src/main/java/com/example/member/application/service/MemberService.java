package com.example.member.application.service;

import com.example.member.application.port.in.ChangePasswordUseCase;
import com.example.member.application.port.in.GetMemberUseCase;
import com.example.member.application.port.in.LoginUseCase;
import com.example.member.application.port.in.SignUpUseCase;
import com.example.member.application.port.in.UpdateProfileUseCase;
import com.example.member.application.port.in.WithdrawUseCase;
import com.example.member.application.port.out.MemberPort;
import com.example.member.application.port.out.TokenPort;
import com.example.member.domain.Member;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class MemberService implements SignUpUseCase, LoginUseCase, GetMemberUseCase,
        UpdateProfileUseCase, ChangePasswordUseCase, WithdrawUseCase {

    private final MemberPort memberPort;
    private final TokenPort tokenPort;
    private final PasswordEncoder passwordEncoder;

    public MemberService(MemberPort memberPort, TokenPort tokenPort, PasswordEncoder passwordEncoder) {
        this.memberPort = memberPort;
        this.tokenPort = tokenPort;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public Long signUp(SignUpCommand command) {
        if (memberPort.existsByEmail(command.email())) {
            throw new IllegalArgumentException("이미 사용 중인 이메일입니다.");
        }
        if (memberPort.existsByNickname(command.nickname())) {
            throw new IllegalArgumentException("이미 사용 중인 닉네임입니다.");
        }
        Member member = Member.create(
                command.email(),
                passwordEncoder.encode(command.password()),
                command.nickname()
        );
        return memberPort.save(member).getId();
    }

    @Override
    public String login(LoginCommand command) {
        Member member = memberPort.findByEmail(command.email())
                .orElseThrow(() -> new IllegalArgumentException("이메일 또는 비밀번호가 올바르지 않습니다."));
        if (!passwordEncoder.matches(command.password(), member.getPassword())) {
            throw new IllegalArgumentException("이메일 또는 비밀번호가 올바르지 않습니다.");
        }
        return tokenPort.generate(member.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public Member getMember(Long memberId) {
        return memberPort.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 회원입니다."));
    }

    @Override
    public void updateProfile(UpdateProfileCommand command) {
        Member member = memberPort.findById(command.memberId())
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 회원입니다."));
        if (!member.getNickname().equals(command.nickname())
                && memberPort.existsByNickname(command.nickname())) {
            throw new IllegalArgumentException("이미 사용 중인 닉네임입니다.");
        }
        member.updateProfile(command.nickname(), command.profileImageUrl(), command.bio());
    }

    @Override
    public void changePassword(ChangePasswordCommand command) {
        Member member = memberPort.findById(command.memberId())
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 회원입니다."));
        if (!passwordEncoder.matches(command.currentPassword(), member.getPassword())) {
            throw new IllegalArgumentException("현재 비밀번호가 올바르지 않습니다.");
        }
        member.changePassword(passwordEncoder.encode(command.newPassword()));
    }

    @Override
    public void withdraw(Long memberId) {
        Member member = memberPort.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 회원입니다."));
        member.withdraw();
    }
}

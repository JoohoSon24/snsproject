package com.example.member.adapter.in.web;

import com.example.common.response.ApiResponse;
import com.example.member.adapter.in.web.dto.ChangePasswordRequest;
import com.example.member.adapter.in.web.dto.LoginRequest;
import com.example.member.adapter.in.web.dto.MemberResponse;
import com.example.member.adapter.in.web.dto.SignUpRequest;
import com.example.member.adapter.in.web.dto.UpdateProfileRequest;
import com.example.member.application.port.in.ChangePasswordUseCase;
import com.example.member.application.port.in.GetMemberUseCase;
import com.example.member.application.port.in.LoginUseCase;
import com.example.member.application.port.in.SignUpUseCase;
import com.example.member.application.port.in.UpdateProfileUseCase;
import com.example.member.application.port.in.WithdrawUseCase;
import com.example.member.application.port.out.MemberPort;
import com.example.member.application.port.out.TokenPort;
import com.example.member.domain.Member;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/members")
public class MemberController {

    private final SignUpUseCase signUpUseCase;
    private final LoginUseCase loginUseCase;
    private final GetMemberUseCase getMemberUseCase;
    private final UpdateProfileUseCase updateProfileUseCase;
    private final ChangePasswordUseCase changePasswordUseCase;
    private final WithdrawUseCase withdrawUseCase;
    private final TokenPort tokenPort;
    private final MemberPort memberPort;

    public MemberController(SignUpUseCase signUpUseCase, LoginUseCase loginUseCase,
                            GetMemberUseCase getMemberUseCase, UpdateProfileUseCase updateProfileUseCase,
                            ChangePasswordUseCase changePasswordUseCase, WithdrawUseCase withdrawUseCase,
                            TokenPort tokenPort, MemberPort memberPort) {
        this.signUpUseCase = signUpUseCase;
        this.loginUseCase = loginUseCase;
        this.getMemberUseCase = getMemberUseCase;
        this.updateProfileUseCase = updateProfileUseCase;
        this.changePasswordUseCase = changePasswordUseCase;
        this.withdrawUseCase = withdrawUseCase;
        this.tokenPort = tokenPort;
        this.memberPort = memberPort;
    }

    // POST /api/members/signup
    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<Long>> signUp(@RequestBody @Valid SignUpRequest request) {
        Long memberId = signUpUseCase.signUp(request.toCommand());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(memberId));
    }

    // POST /api/members/login
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<String>> login(@RequestBody @Valid LoginRequest request) {
        String token = loginUseCase.login(request.toCommand());
        return ResponseEntity.ok(ApiResponse.ok(token));
    }

    // POST /api/members/logout — stateless JWT: 클라이언트가 토큰 삭제. Phase 2에서 블랙리스트(Redis) 추가
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout() {
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    // GET /api/members/me
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<MemberResponse>> getMyInfo(
            @RequestHeader("Authorization") String authHeader) {
        Member member = getMemberUseCase.getMember(extractMemberId(authHeader));
        return ResponseEntity.ok(ApiResponse.ok(MemberResponse.from(member)));
    }

    // PUT /api/members/me
    @PutMapping("/me")
    public ResponseEntity<ApiResponse<Void>> updateProfile(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody @Valid UpdateProfileRequest request) {
        updateProfileUseCase.updateProfile(request.toCommand(extractMemberId(authHeader)));
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    // PUT /api/members/me/password
    @PutMapping("/me/password")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody @Valid ChangePasswordRequest request) {
        changePasswordUseCase.changePassword(request.toCommand(extractMemberId(authHeader)));
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    // DELETE /api/members/me
    @DeleteMapping("/me")
    public ResponseEntity<ApiResponse<Void>> withdraw(
            @RequestHeader("Authorization") String authHeader) {
        withdrawUseCase.withdraw(extractMemberId(authHeader));
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    // GET /api/members/check/nickname?nickname=xxx
    @GetMapping("/check/nickname")
    public ResponseEntity<ApiResponse<Boolean>> checkNickname(@RequestParam String nickname) {
        boolean isDuplicate = memberPort.existsByNickname(nickname);
        return ResponseEntity.ok(ApiResponse.ok(isDuplicate));
    }

    // GET /api/members/check/email?email=xxx
    @GetMapping("/check/email")
    public ResponseEntity<ApiResponse<Boolean>> checkEmail(@RequestParam String email) {
        boolean isDuplicate = memberPort.existsByEmail(email);
        return ResponseEntity.ok(ApiResponse.ok(isDuplicate));
    }

    // GET /api/members/{memberId}
    @GetMapping("/{memberId}")
    public ResponseEntity<ApiResponse<MemberResponse>> getMember(@PathVariable Long memberId) {
        Member member = getMemberUseCase.getMember(memberId);
        return ResponseEntity.ok(ApiResponse.ok(MemberResponse.from(member)));
    }

    private Long extractMemberId(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new IllegalArgumentException("Authorization 헤더가 올바르지 않습니다.");
        }
        return tokenPort.extractMemberId(authHeader.substring(7));
    }
}

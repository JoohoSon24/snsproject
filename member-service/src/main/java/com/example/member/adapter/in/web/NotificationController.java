package com.example.member.adapter.in.web;

import com.example.common.response.ApiResponse;
import com.example.member.adapter.in.web.dto.NotificationSettingResponse;
import com.example.member.adapter.in.web.dto.NotificationSettingUpdateRequest;
import com.example.member.application.port.in.NotificationSettingUseCase;
import com.example.member.application.port.out.TokenPort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/members/me/notification-settings")
public class NotificationController {

    private final NotificationSettingUseCase notificationSettingUseCase;
    private final TokenPort tokenPort;

    public NotificationController(NotificationSettingUseCase notificationSettingUseCase, TokenPort tokenPort) {
        this.notificationSettingUseCase = notificationSettingUseCase;
        this.tokenPort = tokenPort;
    }

    // GET /api/members/me/notification-settings
    @GetMapping
    public ResponseEntity<ApiResponse<NotificationSettingResponse>> getSetting(
            @RequestHeader("Authorization") String authHeader) {
        Long memberId = extractMemberId(authHeader);
        NotificationSettingResponse response =
                NotificationSettingResponse.from(notificationSettingUseCase.getSetting(memberId));
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    // PUT /api/members/me/notification-settings
    @PutMapping
    public ResponseEntity<ApiResponse<Void>> updateSetting(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody NotificationSettingUpdateRequest request) {
        notificationSettingUseCase.updateSetting(request.toCommand(extractMemberId(authHeader)));
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    private Long extractMemberId(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new IllegalArgumentException("Authorization 헤더가 올바르지 않습니다.");
        }
        return tokenPort.extractMemberId(authHeader.substring(7));
    }
}

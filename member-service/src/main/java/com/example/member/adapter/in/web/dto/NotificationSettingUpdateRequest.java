package com.example.member.adapter.in.web.dto;

import com.example.member.application.port.in.NotificationSettingUseCase.UpdateSettingCommand;

public record NotificationSettingUpdateRequest(
        boolean likeEnabled,
        boolean commentEnabled,
        boolean followEnabled
) {
    public UpdateSettingCommand toCommand(Long memberId) {
        return new UpdateSettingCommand(memberId, likeEnabled, commentEnabled, followEnabled);
    }
}

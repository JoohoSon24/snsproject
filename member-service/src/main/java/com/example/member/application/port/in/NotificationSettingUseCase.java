package com.example.member.application.port.in;

import com.example.member.domain.NotificationSetting;

public interface NotificationSettingUseCase {

    NotificationSetting getSetting(Long memberId);

    void updateSetting(UpdateSettingCommand command);

    record UpdateSettingCommand(Long memberId, boolean likeEnabled, boolean commentEnabled, boolean followEnabled) {}
}

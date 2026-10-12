package com.example.member.application.port.out;

import com.example.member.domain.NotificationSetting;

import java.util.Optional;

public interface NotificationSettingPort {

    NotificationSetting save(NotificationSetting setting);

    Optional<NotificationSetting> findByMemberId(Long memberId);
}

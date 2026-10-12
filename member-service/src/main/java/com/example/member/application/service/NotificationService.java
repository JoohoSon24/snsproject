package com.example.member.application.service;

import com.example.member.application.port.in.NotificationSettingUseCase;
import com.example.member.application.port.out.NotificationSettingPort;
import com.example.member.domain.NotificationSetting;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class NotificationService implements NotificationSettingUseCase {

    private final NotificationSettingPort notificationSettingPort;

    public NotificationService(NotificationSettingPort notificationSettingPort) {
        this.notificationSettingPort = notificationSettingPort;
    }

    @Override
    @Transactional(readOnly = true)
    public NotificationSetting getSetting(Long memberId) {
        return notificationSettingPort.findByMemberId(memberId)
                .orElse(NotificationSetting.defaultFor(memberId));
    }

    @Override
    public void updateSetting(UpdateSettingCommand command) {
        NotificationSetting setting = notificationSettingPort.findByMemberId(command.memberId())
                .orElse(NotificationSetting.defaultFor(command.memberId()));
        setting.update(command.likeEnabled(), command.commentEnabled(), command.followEnabled());
        notificationSettingPort.save(setting);
    }
}

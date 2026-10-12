package com.example.member.adapter.out.persistence;

import com.example.member.application.port.out.NotificationSettingPort;
import com.example.member.domain.NotificationSetting;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class NotificationSettingPersistenceAdapter implements NotificationSettingPort {

    private final NotificationSettingJpaRepository jpaRepository;

    public NotificationSettingPersistenceAdapter(NotificationSettingJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public NotificationSetting save(NotificationSetting setting) {
        return jpaRepository.save(setting);
    }

    @Override
    public Optional<NotificationSetting> findByMemberId(Long memberId) {
        return jpaRepository.findByMemberId(memberId);
    }
}

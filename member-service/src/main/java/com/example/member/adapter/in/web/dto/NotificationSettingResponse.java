package com.example.member.adapter.in.web.dto;

import com.example.member.domain.NotificationSetting;

public record NotificationSettingResponse(
        boolean likeEnabled,
        boolean commentEnabled,
        boolean followEnabled
) {
    public static NotificationSettingResponse from(NotificationSetting setting) {
        return new NotificationSettingResponse(
                setting.isLikeEnabled(),
                setting.isCommentEnabled(),
                setting.isFollowEnabled()
        );
    }
}

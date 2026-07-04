package com.smartlife.modules.message.dto;

public record SocialMessageRecord(
        String sourceType,
        Long sourceId,
        Long actorUserId,
        String actorNickname,
        String actorAvatar,
        String title,
        String content,
        String cover,
        String targetType,
        Long targetId,
        String createdAt
) {
}

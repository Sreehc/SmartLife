package com.smartlife.modules.message.dto;

public record MessageListItemResponse(
        String id,
        String category,
        String subType,
        String title,
        String content,
        boolean isRead,
        String createdAt,
        MessageActorResponse actor,
        String cover,
        String targetType,
        Long targetId,
        String actionText
) {
}

package com.smartlife.modules.message.dto;

public record MessageRecord(
        Long id,
        Long userId,
        String messageType,
        String title,
        String content,
        boolean isRead,
        Long bizId,
        String createdAt
) {
}

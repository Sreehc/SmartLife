package com.smartlife.modules.chat.dto;

import java.time.LocalDateTime;

public record ChatMessageRecord(
        Long id,
        Long sessionId,
        String senderType,
        String messageType,
        String content,
        String structuredPayload,
        Long senderId,
        String replyStatus,
        String toolName,
        LocalDateTime createdAt
) {
}

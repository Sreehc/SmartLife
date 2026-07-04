package com.smartlife.modules.chat.dto;

import java.time.LocalDateTime;

public record ChatSessionRecord(
        Long id,
        Long userId,
        Long merchantId,
        Long orderId,
        String status,
        String source,
        String contextPayload,
        String transferStatus,
        String transferReason,
        String closedReason,
        LocalDateTime createdAt,
        LocalDateTime closedAt,
        LocalDateTime lastMessageAt
) {
}

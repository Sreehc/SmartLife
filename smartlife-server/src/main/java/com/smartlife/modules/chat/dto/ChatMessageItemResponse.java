package com.smartlife.modules.chat.dto;

import java.util.List;

public record ChatMessageItemResponse(
        Long id,
        String senderType,
        String messageType,
        String content,
        List<ChatCardPayload> cards,
        String toolName,
        String replyStatus,
        String createdAt
) {
}

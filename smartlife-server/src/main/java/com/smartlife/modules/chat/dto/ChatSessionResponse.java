package com.smartlife.modules.chat.dto;

import java.util.List;

public record ChatSessionResponse(
        Long sessionId,
        String status,
        ChatSessionContext context,
        List<ChatMessageItemResponse> messages,
        String transferStatus,
        String closedAt
) {
}

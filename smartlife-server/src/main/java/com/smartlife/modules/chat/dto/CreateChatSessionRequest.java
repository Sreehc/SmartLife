package com.smartlife.modules.chat.dto;

public record CreateChatSessionRequest(
        Long merchantId,
        Long orderId,
        String sourcePage,
        String initialQuestion
) {
}

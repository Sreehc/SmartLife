package com.smartlife.modules.chat.dto;

public record ChatReplyResponse(
        ChatMessageItemResponse message,
        boolean fallbackUsed,
        String fallbackReason
) {
}

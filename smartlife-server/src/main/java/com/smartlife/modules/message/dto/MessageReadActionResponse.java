package com.smartlife.modules.message.dto;

public record MessageReadActionResponse(
        Long messageId,
        boolean read
) {
}

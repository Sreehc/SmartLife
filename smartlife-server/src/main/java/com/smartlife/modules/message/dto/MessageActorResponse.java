package com.smartlife.modules.message.dto;

public record MessageActorResponse(
        Long userId,
        String nickname,
        String avatar
) {
}

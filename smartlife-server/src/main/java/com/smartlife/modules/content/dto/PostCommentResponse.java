package com.smartlife.modules.content.dto;

public record PostCommentResponse(
        Long id,
        Long userId,
        String userNickname,
        String userAvatar,
        String content,
        String createdAt
) {
}

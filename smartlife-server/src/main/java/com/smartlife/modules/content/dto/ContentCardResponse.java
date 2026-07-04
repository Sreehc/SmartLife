package com.smartlife.modules.content.dto;

public record ContentCardResponse(
        Long id,
        String postType,
        String title,
        String cover,
        Long authorId,
        String authorName,
        String authorAvatar,
        int likeCount,
        int favoriteCount,
        int commentCount,
        Long merchantId,
        String merchantName
) {
}

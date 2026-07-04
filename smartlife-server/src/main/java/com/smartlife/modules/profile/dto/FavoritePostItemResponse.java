package com.smartlife.modules.profile.dto;

public record FavoritePostItemResponse(
        Long postId,
        String postType,
        String title,
        String cover,
        Long authorId,
        String authorName,
        String authorAvatar,
        int likeCount,
        int favoriteCount,
        int commentCount,
        String favoritedAt
) {
}

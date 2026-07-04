package com.smartlife.modules.content.dto;

public record ContentFeedRecord(
        Long id,
        String postType,
        String title,
        String cover,
        Long authorId,
        String authorName,
        String authorAvatar,
        String authorBio,
        Integer authorLevel,
        Integer authorGrowthValue,
        int likeCount,
        int favoriteCount,
        int commentCount,
        Long cityId,
        Long districtId,
        String status,
        String publishedAt,
        Long merchantId,
        String merchantName
) {
}

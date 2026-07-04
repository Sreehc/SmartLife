package com.smartlife.modules.content.dto;

public record ContentDetailRecord(
        Long id,
        Long authorId,
        String postType,
        String title,
        String content,
        Long cityId,
        Long districtId,
        String status,
        int likeCount,
        int favoriteCount,
        int commentCount,
        int shareCount,
        String publishedAt,
        String authorName,
        String authorAvatar,
        String authorBio,
        Integer authorLevel,
        Integer authorGrowthValue
) {
}

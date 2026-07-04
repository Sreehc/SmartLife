package com.smartlife.modules.merchantadmin.dto;

public record MerchantAdminPostItemResponse(
        Long postId,
        String postType,
        String title,
        String authorName,
        String relationType,
        String status,
        int likeCount,
        int favoriteCount,
        int commentCount,
        String publishedAt
) {
}

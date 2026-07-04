package com.smartlife.modules.admin.dto;

public record AdminPostReviewItemResponse(
        Long postId,
        String postType,
        String title,
        String authorName,
        String merchantName,
        String status,
        String publishedAt
) {
}

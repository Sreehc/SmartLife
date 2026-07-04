package com.smartlife.modules.admin.dto;

public record AdminReviewAuditItemResponse(
        Long reviewId,
        String merchantName,
        String userNickname,
        int score,
        String content,
        String status,
        String createdAt
) {
}

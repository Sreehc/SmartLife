package com.smartlife.modules.merchantadmin.dto;

public record MerchantAdminReviewItemResponse(
        Long reviewId,
        String userNickname,
        int score,
        String content,
        String status,
        String createdAt
) {
}

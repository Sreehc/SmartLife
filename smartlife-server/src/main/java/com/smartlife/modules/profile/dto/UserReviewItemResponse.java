package com.smartlife.modules.profile.dto;

public record UserReviewItemResponse(
        Long reviewId,
        Long orderId,
        Long merchantId,
        String merchantName,
        int score,
        String content,
        int likeCount,
        String createdAt
) {
}

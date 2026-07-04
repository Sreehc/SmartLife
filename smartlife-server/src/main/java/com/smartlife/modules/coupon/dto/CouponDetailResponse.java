package com.smartlife.modules.coupon.dto;

public record CouponDetailResponse(
        Long id,
        Long merchantId,
        String title,
        String couponType,
        double originPrice,
        double salePrice,
        String startTime,
        String endTime,
        String status,
        int limitPerUser,
        String description,
        int totalStock,
        int availableStock,
        int soldStock
) {
}

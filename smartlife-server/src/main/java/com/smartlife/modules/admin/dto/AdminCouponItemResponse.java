package com.smartlife.modules.admin.dto;

public record AdminCouponItemResponse(
        Long couponId,
        Long merchantId,
        String merchantName,
        String title,
        String couponType,
        String status,
        double salePrice,
        int availableStock,
        String startTime,
        String endTime
) {
}

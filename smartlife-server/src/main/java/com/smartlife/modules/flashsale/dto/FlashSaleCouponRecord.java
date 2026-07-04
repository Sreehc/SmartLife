package com.smartlife.modules.flashsale.dto;

public record FlashSaleCouponRecord(
        Long couponId,
        Long merchantId,
        String title,
        String couponType,
        String status,
        String startTime,
        String endTime,
        int limitPerUser,
        double originPrice,
        double salePrice,
        int totalStock,
        int availableStock,
        int soldStock
) {
}

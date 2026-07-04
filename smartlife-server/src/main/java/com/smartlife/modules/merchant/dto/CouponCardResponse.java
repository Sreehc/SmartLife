package com.smartlife.modules.merchant.dto;

public record CouponCardResponse(
        Long id,
        String title,
        String couponType,
        double originPrice,
        double salePrice,
        String startTime,
        String endTime,
        String status,
        int availableStock
) {
}

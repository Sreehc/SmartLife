package com.smartlife.modules.merchantadmin.dto;

public record MerchantAdminCouponItemResponse(
        Long couponId,
        String title,
        String couponType,
        String status,
        double salePrice,
        double originPrice,
        int availableStock,
        String startTime,
        String endTime
) {
}

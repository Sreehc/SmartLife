package com.smartlife.modules.merchantadmin.dto;

public record MerchantAdminCouponCreateRequest(
        String title,
        String couponType,
        double originPrice,
        double salePrice,
        String startTime,
        String endTime,
        int limitPerUser,
        String description,
        int totalStock
) {
}

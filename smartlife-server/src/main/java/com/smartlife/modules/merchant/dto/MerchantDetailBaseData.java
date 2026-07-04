package com.smartlife.modules.merchant.dto;

public record MerchantDetailBaseData(
        Long id,
        String name,
        String cover,
        double rating,
        int saleCount,
        double avgPrice,
        String distanceText,
        String businessStatus,
        String address
) {
}

package com.smartlife.modules.profile.dto;

public record FavoriteMerchantItemResponse(
        Long merchantId,
        String merchantName,
        String cover,
        double rating,
        int saleCount,
        double avgPrice,
        String distanceText,
        String couponBrief,
        String favoritedAt
) {
}

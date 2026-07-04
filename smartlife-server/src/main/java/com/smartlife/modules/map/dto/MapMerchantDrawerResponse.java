package com.smartlife.modules.map.dto;

import com.smartlife.modules.merchant.dto.MerchantCardResponse;

public record MapMerchantDrawerResponse(
        MerchantCardResponse merchant,
        String distanceText,
        double rating,
        double avgPrice,
        String couponBrief
) {
}

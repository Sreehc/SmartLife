package com.smartlife.modules.order.dto;

import com.smartlife.modules.merchant.dto.CouponCardResponse;
import com.smartlife.modules.merchant.dto.MerchantCardResponse;

public record OrderPreviewResponse(
        String sourceType,
        Long claimId,
        String taskNo,
        String existingOrderNo,
        MerchantCardResponse merchant,
        CouponCardResponse coupon,
        double payAmount,
        String notice
) {
}

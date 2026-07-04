package com.smartlife.modules.order.dto;

import com.smartlife.modules.merchant.dto.CouponCardResponse;
import com.smartlife.modules.merchant.dto.MerchantCardResponse;

public record OrderDetailResponse(
        Long orderId,
        String orderNo,
        String status,
        String sourceType,
        MerchantCardResponse merchant,
        CouponCardResponse coupon,
        double payAmount,
        String verifyCode,
        String payTime,
        String verifiedAt,
        String afterSaleStatus,
        String afterSaleReason
) {
}

package com.smartlife.modules.order.dto;

import java.time.LocalDateTime;

public record OrderRecord(
        Long id,
        String orderNo,
        Long userId,
        Long merchantId,
        Long couponId,
        Long claimId,
        String sourceType,
        String status,
        Double payAmount,
        LocalDateTime payTime,
        String verifyCode,
        LocalDateTime verifiedAt,
        String refundReason,
        String afterSaleStatus,
        String afterSaleReason,
        LocalDateTime afterSaleAppliedAt,
        LocalDateTime afterSaleHandledAt
) {
}

package com.smartlife.modules.coupon.dto;

public record CouponClaimResponse(
        Long claimId,
        Long couponId,
        String status,
        String message
) {
}

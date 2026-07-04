package com.smartlife.modules.merchantadmin.dto;

public record MerchantVerifyResponse(
        String verifyCode,
        String orderNo,
        String status,
        String message
) {
}

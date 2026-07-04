package com.smartlife.modules.merchantadmin.dto;

public record MerchantVerifyRecordItemResponse(
        Long recordId,
        String orderNo,
        String verifyCode,
        String verifyResult,
        String createdAt
) {
}

package com.smartlife.modules.flashsale.dto;

public record FlashSalePurchaseMessage(
        String taskNo,
        String requestNo,
        Long couponId,
        Long merchantId,
        Long userId
) {
}

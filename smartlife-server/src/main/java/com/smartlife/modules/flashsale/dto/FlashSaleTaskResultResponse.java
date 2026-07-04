package com.smartlife.modules.flashsale.dto;

public record FlashSaleTaskResultResponse(
        String taskNo,
        String purchaseStatus,
        String message,
        String orderNo
) {
}

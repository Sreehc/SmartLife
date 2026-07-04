package com.smartlife.modules.flashsale.dto;

public record FlashSaleStockResponse(
        Long couponId,
        String status,
        int availableStock,
        boolean userPurchased
) {
}

package com.smartlife.modules.chat.dto;

public record ChatSessionContext(
        Long merchantId,
        String merchantName,
        Long orderId,
        String orderNo,
        String sourcePage
) {
}

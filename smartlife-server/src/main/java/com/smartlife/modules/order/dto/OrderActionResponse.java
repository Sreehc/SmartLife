package com.smartlife.modules.order.dto;

public record OrderActionResponse(
        String orderNo,
        String status,
        String message
) {
}

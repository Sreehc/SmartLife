package com.smartlife.modules.order.dto;

public record OrderPreviewRequest(
        Long claimId,
        String taskNo
) {
}

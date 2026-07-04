package com.smartlife.modules.merchantadmin.dto;

public record MerchantAdminActionResponse(
        Long targetId,
        String status,
        String message
) {
}

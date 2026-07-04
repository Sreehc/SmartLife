package com.smartlife.modules.admin.dto;

public record AdminConfigActionResponse(
        String targetType,
        Long targetId,
        String status,
        String message
) {
}

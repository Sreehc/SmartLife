package com.smartlife.modules.admin.dto;

public record AdminUserItemResponse(
        Long userId,
        String nickname,
        String email,
        String status,
        Integer level,
        Integer growthValue
) {
}

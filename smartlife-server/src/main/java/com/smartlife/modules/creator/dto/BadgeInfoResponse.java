package com.smartlife.modules.creator.dto;

public record BadgeInfoResponse(
        Long id,
        String name,
        String badgeType,
        String description
) {
}

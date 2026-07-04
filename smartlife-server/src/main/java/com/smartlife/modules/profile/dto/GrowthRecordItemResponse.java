package com.smartlife.modules.profile.dto;

public record GrowthRecordItemResponse(
        String eventType,
        int growthValue,
        Long bizId,
        String createdAt
) {
}

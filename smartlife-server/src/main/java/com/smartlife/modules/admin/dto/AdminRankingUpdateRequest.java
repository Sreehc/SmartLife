package com.smartlife.modules.admin.dto;

public record AdminRankingUpdateRequest(
        String title,
        String summary,
        String status
) {
}

package com.smartlife.modules.admin.dto;

public record AdminRankingConfigItemResponse(
        Long boardId,
        String boardType,
        String title,
        String summary,
        String status,
        String topMerchantName
) {
}

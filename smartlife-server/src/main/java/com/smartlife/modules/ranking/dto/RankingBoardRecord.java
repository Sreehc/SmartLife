package com.smartlife.modules.ranking.dto;

public record RankingBoardRecord(
        Long id,
        String boardType,
        String title,
        String summary,
        Long cityId,
        Long categoryId,
        Long topMerchantId,
        String topMerchantName
) {
}

package com.smartlife.modules.ranking.dto;

public record RankingListItemResponse(
        Long id,
        String boardType,
        String title,
        String summary,
        Long topMerchantId,
        String topMerchantName,
        Long topGuideId,
        String topGuideTitle
) {
}

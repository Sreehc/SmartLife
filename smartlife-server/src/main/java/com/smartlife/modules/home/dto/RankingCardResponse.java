package com.smartlife.modules.home.dto;

public record RankingCardResponse(
        Long id,
        String title,
        String summary,
        Long merchantId,
        String merchantName,
        String boardType
) {
}

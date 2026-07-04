package com.smartlife.modules.ranking.dto;

public record RankingMerchantRecord(
        Long merchantId,
        String merchantName,
        Integer rankNo,
        Double score,
        String reason
) {
}

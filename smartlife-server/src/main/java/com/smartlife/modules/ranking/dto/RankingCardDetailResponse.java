package com.smartlife.modules.ranking.dto;

import com.smartlife.modules.home.dto.RankingCardResponse;
import com.smartlife.modules.merchant.dto.MerchantCardResponse;
import java.util.List;

public record RankingCardDetailResponse(
        RankingCardResponse board,
        List<MerchantCardResponse> merchants
) {
}

package com.smartlife.modules.home.dto;

import com.smartlife.modules.content.dto.ContentCardResponse;
import com.smartlife.modules.merchant.dto.MerchantCardResponse;

public record HomeFeedItemResponse(
        String type,
        String key,
        ContentCardResponse content,
        RankingCardResponse ranking,
        BenefitCardResponse benefit,
        MerchantCardResponse merchant
) {
}

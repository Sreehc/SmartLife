package com.smartlife.modules.home.dto;

import java.util.List;

public record HomeFeedResponse(
        List<CategoryGridItemResponse> categories,
        List<RankingCardResponse> rankingCards,
        List<BenefitCardResponse> benefitCards,
        List<HomeFeedItemResponse> items,
        int pageNo,
        int pageSize,
        boolean hasMore
) {
}

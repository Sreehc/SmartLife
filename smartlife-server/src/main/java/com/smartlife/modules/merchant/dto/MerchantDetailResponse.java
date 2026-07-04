package com.smartlife.modules.merchant.dto;

import com.smartlife.modules.content.dto.ContentCardResponse;
import com.smartlife.modules.home.dto.RankingCardResponse;
import java.util.List;

public record MerchantDetailResponse(
        Long id,
        String name,
        List<String> images,
        double rating,
        int saleCount,
        double avgPrice,
        String distanceText,
        String businessStatus,
        String address,
        List<String> tags,
        List<CouponCardResponse> couponList,
        MerchantReviewSummaryResponse reviewSummary,
        List<ContentCardResponse> relatedContents,
        List<MerchantReviewResponse> reviews,
        List<MerchantCardResponse> similarMerchants,
        List<RankingCardResponse> rankings
    ) {
}

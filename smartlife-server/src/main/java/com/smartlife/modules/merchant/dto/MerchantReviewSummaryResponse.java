package com.smartlife.modules.merchant.dto;

import java.util.List;

public record MerchantReviewSummaryResponse(
        String summary,
        List<MerchantReviewKeywordResponse> keywords,
        int reviewCount
) {
}

package com.smartlife.modules.ranking.dto;

import com.smartlife.modules.content.dto.ContentFeedItemResponse;
import com.smartlife.modules.content.dto.RelatedMerchantSummaryResponse;
import java.util.List;

public record RankingDetailItemResponse(
        Long id,
        String boardType,
        String title,
        String summary,
        List<RelatedMerchantSummaryResponse> topMerchants,
        List<ContentFeedItemResponse> featuredContents
) {
}

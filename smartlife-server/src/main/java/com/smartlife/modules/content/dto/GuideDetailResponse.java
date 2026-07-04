package com.smartlife.modules.content.dto;

import com.smartlife.modules.home.dto.RankingCardResponse;
import java.util.List;

public record GuideDetailResponse(
        Long id,
        String postType,
        String title,
        String content,
        List<PostMediaResponse> mediaList,
        PostAuthorResponse author,
        List<String> topics,
        List<RelatedMerchantSummaryResponse> relatedMerchants,
        PostInteractionStateResponse interaction,
        int likeCount,
        int favoriteCount,
        int commentCount,
        String publishedAt,
        List<PostCommentResponse> comments,
        List<ContentFeedItemResponse> relatedContents,
        List<String> sceneTags,
        String recommendedReason,
        List<RelatedMerchantSummaryResponse> merchantList,
        List<RankingCardResponse> rankingRefs
) {
}

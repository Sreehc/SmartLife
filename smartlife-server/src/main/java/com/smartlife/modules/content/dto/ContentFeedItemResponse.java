package com.smartlife.modules.content.dto;

public record ContentFeedItemResponse(
        Long id,
        String postType,
        String title,
        String cover,
        PostAuthorResponse author,
        int likeCount,
        int favoriteCount,
        int commentCount,
        RelatedMerchantSummaryResponse relatedMerchant,
        PostInteractionStateResponse interaction
) {
}

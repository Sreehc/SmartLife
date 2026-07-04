package com.smartlife.modules.creator.dto;

import com.smartlife.modules.content.dto.ContentFeedItemResponse;
import com.smartlife.modules.home.dto.RankingCardResponse;
import java.util.List;

public record CreatorProfileDetailResponse(
        Long userId,
        String nickname,
        String avatar,
        String bio,
        String backgroundImage,
        Integer level,
        Integer growthValue,
        Integer fansCount,
        Integer followCount,
        Integer likeReceivedCount,
        String tasteProfileSummary,
        List<BadgeInfoResponse> badges,
        List<ContentFeedItemResponse> featuredPosts,
        List<ContentFeedItemResponse> guideCollections,
        List<RankingCardResponse> rankingRecords,
        boolean isFollowing
) {
}

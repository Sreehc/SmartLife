package com.smartlife.modules.profile.dto;

import com.smartlife.modules.creator.dto.BadgeInfoResponse;
import com.smartlife.modules.user.dto.UserProfileResponse;
import java.util.List;

public record ProfileDashboardResponse(
        UserProfileResponse user,
        int level,
        int growthValue,
        int nextLevelValue,
        List<BadgeInfoResponse> badges,
        int fansCount,
        int followCount,
        int likedCount,
        FootprintStatsResponse footprintStats,
        String tasteProfileSummary,
        int favoriteMerchantCount,
        int favoritePostCount,
        int pendingReviewCount,
        int recentBrowseCount,
        int availableCouponCount,
        int dynamicCount,
        int noteCount,
        int reviewCount,
        List<ProfileQuickActionResponse> quickActions
) {
}

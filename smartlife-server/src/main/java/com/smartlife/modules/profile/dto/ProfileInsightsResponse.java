package com.smartlife.modules.profile.dto;

import java.util.List;

public record ProfileInsightsResponse(
        FootprintStatsResponse footprintStats,
        TasteProfileResponse tasteProfile,
        int checkinCount,
        List<RecentBrowseItemResponse> recentBrowse,
        int pendingReviewCount
) {
}

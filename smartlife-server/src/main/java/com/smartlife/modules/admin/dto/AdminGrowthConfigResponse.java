package com.smartlife.modules.admin.dto;

public record AdminGrowthConfigResponse(
        int publishNoteGrowth,
        int publishGuideGrowth,
        int checkinGrowth,
        int contentLikedGrowth,
        int contentFavoritedGrowth,
        String badgeRuleSummary,
        String updatedAt
) {
}

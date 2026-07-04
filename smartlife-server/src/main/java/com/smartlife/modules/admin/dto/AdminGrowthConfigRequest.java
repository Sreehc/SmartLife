package com.smartlife.modules.admin.dto;

public record AdminGrowthConfigRequest(
        int publishNoteGrowth,
        int publishGuideGrowth,
        int checkinGrowth,
        int contentLikedGrowth,
        int contentFavoritedGrowth,
        String badgeRuleSummary
) {
}

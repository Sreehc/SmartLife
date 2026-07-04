package com.smartlife.modules.profile.dto;

import com.smartlife.modules.creator.dto.BadgeInfoResponse;
import java.util.List;

public record UserGrowthInfoResponse(
        int currentLevel,
        int currentGrowthValue,
        int nextLevelThreshold,
        double growthProgress,
        List<BadgeInfoResponse> badges,
        List<GrowthRecordItemResponse> growthRecords,
        List<String> growthRuleSummary
) {
}

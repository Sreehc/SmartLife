package com.smartlife.modules.profile.dto;

public record TasteProfileResponse(
        int mealCount,
        int categoryUnlockedCount,
        String summary
) {
}

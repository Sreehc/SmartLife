package com.smartlife.modules.profile.dto;

public record RecentBrowseItemResponse(
        Long id,
        String targetType,
        Long targetId,
        Long merchantId,
        String cover,
        String title,
        String browsedAt
) {
}

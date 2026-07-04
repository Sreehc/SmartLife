package com.smartlife.modules.profile.dto;

public record RecentBrowseRecord(
        Long id,
        Long userId,
        String targetType,
        Long targetId,
        Long merchantId,
        String cover,
        String title,
        String browsedAt
) {
}

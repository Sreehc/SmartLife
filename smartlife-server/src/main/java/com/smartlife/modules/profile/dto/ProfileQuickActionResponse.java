package com.smartlife.modules.profile.dto;

public record ProfileQuickActionResponse(
        String key,
        String title,
        String icon,
        String route,
        int count
) {
}

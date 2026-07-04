package com.smartlife.modules.admin.dto;

import java.util.Map;

public record AdminChatConfigResponse(
        String faqText,
        String sensitiveWords,
        Map<String, Boolean> toolSwitches,
        boolean humanTransferEnabled,
        String updatedAt
) {
}

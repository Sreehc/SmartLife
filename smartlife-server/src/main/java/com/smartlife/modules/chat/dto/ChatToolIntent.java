package com.smartlife.modules.chat.dto;

import java.util.Map;

public record ChatToolIntent(
        String toolName,
        Map<String, Object> arguments
) {
}

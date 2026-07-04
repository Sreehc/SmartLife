package com.smartlife.modules.chat.dto;

import java.util.Map;

public record ToolExecutionRequest(
        Long sessionId,
        Long userId,
        String traceId,
        String toolName,
        Map<String, Object> arguments,
        ChatSessionContext context
) {
}

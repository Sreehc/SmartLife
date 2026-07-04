package com.smartlife.modules.chat.dto;

import java.util.List;
import java.util.Map;

public record ToolExecutionResult(
        String toolName,
        String content,
        String messageType,
        List<ChatCardPayload> cards,
        Map<String, Object> rawResult,
        boolean fallbackUsed,
        String fallbackReason
) {
}

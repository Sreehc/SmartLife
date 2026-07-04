package com.smartlife.modules.chat.dto;

import java.util.Map;

public record ChatCardPayload(
        String cardType,
        Map<String, Object> payload
) {
}

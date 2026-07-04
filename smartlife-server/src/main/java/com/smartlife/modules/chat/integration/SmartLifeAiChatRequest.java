package com.smartlife.modules.chat.integration;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Map;

/**
 * 调用 smartlife-ai /chat 的请求体，对齐其 ChatRequest。
 *
 * <p>字段名用下划线风格并通过 {@link JsonProperty} 映射，匹配 FastAPI 侧的 snake_case。
 * user_id / conv_id 由 SmartLife 注入（见集成设计 §3.1、约束 C1）：
 * conv_id 用 sessionId、user_id 用 userId，打通 smartlife-ai 记忆键与本地会话。
 */
public record SmartLifeAiChatRequest(
        String message,
        @JsonProperty("user_id") String userId,
        @JsonProperty("conv_id") String convId,
        @JsonProperty("biz_context") Map<String, Object> bizContext
) {
}

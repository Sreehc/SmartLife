package com.smartlife.modules.chat.integration;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Map;

/**
 * smartlife-ai /chat 的响应体。
 *
 * <p>{@code structured_data} 为卡片方案 2（集成设计 §6.2）新增字段：smartlife-ai 把工具
 * 回调拿到的关键业务字段（如订单状态）结构化带回，SmartLife 据此映射成 ChatCardPayload。
 * 用 {@link JsonIgnoreProperties} 容忍未来新增字段，避免反序列化失败。
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record SmartLifeAiChatResponse(
        @JsonProperty("conv_id") String convId,
        String response,
        String intent,
        @JsonProperty("agent_type") String agentType,
        boolean escalated,
        @JsonProperty("latency_ms") double latencyMs,
        @JsonProperty("knowledge_used") boolean knowledgeUsed,
        @JsonProperty("structured_data") Map<String, Object> structuredData
) {
}

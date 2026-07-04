package com.smartlife.modules.chat.integration;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartlife.config.SmartLifeProperties;
import com.smartlife.modules.chat.dto.ChatCardPayload;
import com.smartlife.modules.chat.dto.ChatSessionContext;
import com.smartlife.modules.chat.dto.ToolExecutionResult;
import com.smartlife.modules.chat.entity.AiToolCallLogEntity;
import com.smartlife.modules.chat.mapper.ChatMapper;
import com.smartlife.modules.chat.service.ChatHostService;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * 客服回复生成的委托层：优先 smartlife-ai，失败降级规则客服（集成设计 §3.2）。
 *
 * <p>把 {@code ChatService.sendMessage} 中「生成回复」那一段抽到这里，使 ChatService
 * 的事务/落库结构不受侵入（约束 C4）。本类只负责：
 * <ol>
 *   <li>组装 {@link SmartLifeAiChatRequest}（conv_id=sessionId、user_id=userId、biz_context，约束 C1）。</li>
 *   <li>调用 {@link SmartLifeAiClient}；成功则映射为 {@link ToolExecutionResult}，
 *       方案 2 下把 {@code structured_data} 映射成 {@link ChatCardPayload}（设计 §6.2）。</li>
 *   <li>不可用（{@link SmartLifeAiUnavailableException}）时回落 {@link ChatHostService} 规则客服（约束 C5）。</li>
 *   <li>写 {@code ai_tool_call_log} 审计，call_status 取 SUCCESS / DEGRADED / FAILED（约束 C6）。</li>
 * </ol>
 *
 * <p>{@code enabled=false} 时完全跳过 AI，等价于今天的纯规则客服（设计 §3.5）。
 */
@Component
public class SmartLifeAiChatDelegate {

    private static final Logger log = LoggerFactory.getLogger(SmartLifeAiChatDelegate.class);

    private final SmartLifeAiClient client;
    private final ChatHostService chatHostService;
    private final ChatMapper chatMapper;
    private final SmartLifeProperties.SmartLifeAi config;
    private final ObjectMapper objectMapper;

    public SmartLifeAiChatDelegate(
            SmartLifeAiClient client,
            ChatHostService chatHostService,
            ChatMapper chatMapper,
            SmartLifeProperties properties,
            ObjectMapper objectMapper
    ) {
        this.client = client;
        this.chatHostService = chatHostService;
        this.chatMapper = chatMapper;
        this.config = properties.getSmartlifeAi();
        this.objectMapper = objectMapper;
    }

    /**
     * 生成回复。永不抛业务异常——任何 AI 侧问题都以规则客服兜底返回。
     */
    public AiReplyOutcome reply(Long sessionId, Long userId, ChatSessionContext context, String content) {
        String traceId = "chat-" + UUID.randomUUID();
        long startedAt = System.currentTimeMillis();

        // 总开关关闭：直接走规则客服，行为等同今天（不写 AI 审计）。
        if (!config.isEnabled()) {
            ToolExecutionResult ruleResult = safeRuleReply(sessionId, userId, context, content);
            return new AiReplyOutcome(ruleResult, false, null, "SUCCESS");
        }

        try {
            SmartLifeAiChatRequest request = buildRequest(sessionId, userId, context, content);
            SmartLifeAiChatResponse ai = client.chat(request);
            ToolExecutionResult result = toToolExecutionResult(ai);
            long latency = System.currentTimeMillis() - startedAt;
            writeToolLog(sessionId, traceId,
                    firstNonBlank(ai.intent(), "smartlife_ai_chat"),
                    Map.of("content", content, "biz_context", nullSafe(request.bizContext())),
                    toResponsePayload(ai),
                    "SUCCESS", latency, false, null);
            return new AiReplyOutcome(result, ai.escalated(), ai.response(), "SUCCESS");
        } catch (SmartLifeAiUnavailableException ex) {
            // smartlife-ai 整体不可用 → 降级规则客服（约束 C5），call_status=DEGRADED（约束 C6）。
            log.warn("smartlife-ai 不可用，降级规则客服: {}", ex.getMessage());
            ToolExecutionResult ruleResult = safeRuleReply(sessionId, userId, context, content);
            long latency = System.currentTimeMillis() - startedAt;
            writeToolLog(sessionId, traceId, "fallback",
                    Map.of("content", content),
                    ruleResult.rawResult(),
                    "DEGRADED", latency, true, ex.getMessage());
            return new AiReplyOutcome(ruleResult, false, null, "DEGRADED");
        }
    }

    /** 规则客服兜底，且其自身也可能抛异常，再包一层 FAQ fallback，保证永不失败。 */
    private ToolExecutionResult safeRuleReply(Long sessionId, Long userId, ChatSessionContext context, String content) {
        try {
            return chatHostService.reply(sessionId, userId, context, content);
        } catch (Exception ex) {
            log.warn("规则客服也失败，走 FAQ 兜底: {}", ex.getMessage());
            return chatHostService.fallback(null, content);
        }
    }

    private SmartLifeAiChatRequest buildRequest(Long sessionId, Long userId, ChatSessionContext context, String content) {
        Map<String, Object> bizContext = new LinkedHashMap<>();
        if (context != null) {
            if (context.merchantId() != null) {
                bizContext.put("merchantId", context.merchantId());
            }
            if (context.merchantName() != null) {
                bizContext.put("merchantName", context.merchantName());
            }
            if (context.orderId() != null) {
                bizContext.put("orderId", context.orderId());
            }
            if (context.orderNo() != null) {
                bizContext.put("orderNo", context.orderNo());
            }
            if (context.sourcePage() != null) {
                bizContext.put("sourcePage", context.sourcePage());
            }
        }
        return new SmartLifeAiChatRequest(
                content,
                String.valueOf(userId),          // user_id：SmartLife 注入，AI 全程透传（C1）
                String.valueOf(sessionId),       // conv_id=sessionId，打通记忆键
                bizContext.isEmpty() ? null : bizContext
        );
    }

    /**
     * 把 smartlife-ai 响应映射为 ToolExecutionResult。
     *
     * <p>方案 2：若响应带 structured_data，按 intent 映射成结构化卡片；否则纯文本。
     */
    private ToolExecutionResult toToolExecutionResult(SmartLifeAiChatResponse ai) {
        List<ChatCardPayload> cards = buildCards(ai);
        String messageType = cards.isEmpty() ? "TEXT" : "TEXT_WITH_CARD";
        return new ToolExecutionResult(
                firstNonBlank(ai.intent(), "smartlife_ai_chat"),
                ai.response(),
                messageType,
                cards,
                toResponsePayload(ai),
                false,                           // AI 正常返回即非 fallback
                null
        );
    }

    /** 按 intent 把 structured_data 映射成卡片（方案 2，设计 §6.2）。 */
    private List<ChatCardPayload> buildCards(SmartLifeAiChatResponse ai) {
        Map<String, Object> data = ai.structuredData();
        if (data == null || data.isEmpty()) {
            return List.of();
        }
        String cardType = switch (firstNonBlank(ai.intent(), "")) {
            case "get_order_status", "create_after_sale_ticket", "billing" -> "ORDER_STATUS";
            case "list_coupons" -> "COUPON_LIST";
            case "query_merchant" -> "MERCHANT_CARD";
            case "list_rankings" -> "RANKING_LIST";
            default -> null;
        };
        if (cardType == null) {
            return List.of();
        }
        return List.of(new ChatCardPayload(cardType, data));
    }

    private Map<String, Object> toResponsePayload(SmartLifeAiChatResponse ai) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("response", ai.response());
        payload.put("intent", ai.intent());
        payload.put("agentType", ai.agentType());
        payload.put("escalated", ai.escalated());
        payload.put("knowledgeUsed", ai.knowledgeUsed());
        if (ai.structuredData() != null) {
            payload.put("structuredData", ai.structuredData());
        }
        return payload;
    }

    private void writeToolLog(
            Long sessionId, String traceId, String toolName,
            Object requestPayload, Object responsePayload,
            String status, long latencyMs, boolean fallbackUsed, String errorMessage
    ) {
        AiToolCallLogEntity logEntity = new AiToolCallLogEntity();
        logEntity.setSessionId(sessionId);
        logEntity.setTraceId(traceId);
        logEntity.setToolName(toolName);
        logEntity.setRequestPayload(writeJson(requestPayload));
        logEntity.setResponsePayload(writeJson(responsePayload));
        logEntity.setCallStatus(status);
        logEntity.setLatencyMs(latencyMs);
        logEntity.setFallbackUsed(fallbackUsed);
        logEntity.setErrorMessage(errorMessage);
        chatMapper.insertToolCallLog(logEntity);
    }

    private String writeJson(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException ex) {
            return null;
        }
    }

    private static Map<String, Object> nullSafe(Map<String, Object> value) {
        return value == null ? Map.of() : value;
    }

    private static String firstNonBlank(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }
}

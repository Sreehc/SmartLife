package com.smartlife.modules.chat.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartlife.common.BusinessException;
import com.smartlife.common.ErrorCode;
import com.smartlife.modules.chat.dto.ChatCardPayload;
import com.smartlife.modules.chat.dto.ChatMessageItemResponse;
import com.smartlife.modules.chat.dto.ChatMessageRecord;
import com.smartlife.modules.chat.dto.ChatReplyResponse;
import com.smartlife.modules.chat.dto.ChatSessionContext;
import com.smartlife.modules.chat.dto.ChatSessionRecord;
import com.smartlife.modules.chat.dto.ChatSessionResponse;
import com.smartlife.modules.chat.dto.CloseChatSessionRequest;
import com.smartlife.modules.chat.dto.CreateChatSessionRequest;
import com.smartlife.modules.chat.dto.SendChatMessageRequest;
import com.smartlife.modules.chat.dto.ToolExecutionResult;
import com.smartlife.modules.chat.dto.TransferChatSessionRequest;
import com.smartlife.modules.chat.entity.AiToolCallLogEntity;
import com.smartlife.modules.chat.integration.AiReplyOutcome;
import com.smartlife.modules.chat.integration.SmartLifeAiChatDelegate;
import com.smartlife.modules.chat.entity.ChatMessageEntity;
import com.smartlife.modules.chat.entity.ChatSessionEntity;
import com.smartlife.modules.chat.mapper.ChatMapper;
import com.smartlife.modules.merchant.dto.MerchantCardResponse;
import com.smartlife.modules.merchant.mapper.MerchantMapper;
import com.smartlife.modules.order.dto.OrderRecord;
import com.smartlife.modules.order.mapper.OrderMapper;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ChatService {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final ChatMapper chatMapper;
    private final MerchantMapper merchantMapper;
    private final OrderMapper orderMapper;
    private final ChatHostService chatHostService;
    private final ObjectMapper objectMapper;
    private final SmartLifeAiChatDelegate aiChatDelegate;

    public ChatService(
            ChatMapper chatMapper,
            MerchantMapper merchantMapper,
            OrderMapper orderMapper,
            ChatHostService chatHostService,
            ObjectMapper objectMapper,
            SmartLifeAiChatDelegate aiChatDelegate
    ) {
        this.chatMapper = chatMapper;
        this.merchantMapper = merchantMapper;
        this.orderMapper = orderMapper;
        this.chatHostService = chatHostService;
        this.objectMapper = objectMapper;
        this.aiChatDelegate = aiChatDelegate;
    }

    @Transactional
    public ChatSessionResponse createSession(Long userId, CreateChatSessionRequest request) {
        ChatSessionContext context = buildContext(userId, request.merchantId(), request.orderId(), request.sourcePage());
        ChatSessionEntity session = new ChatSessionEntity();
        session.setUserId(userId);
        session.setMerchantId(request.merchantId());
        session.setOrderId(request.orderId());
        session.setStatus("OPEN");
        session.setSource(request.sourcePage() == null || request.sourcePage().isBlank() ? "APP" : request.sourcePage());
        session.setContextPayload(writeJson(context));
        session.setTransferStatus("NONE");
        session.setLastMessageAt(LocalDateTime.now());
        chatMapper.insertSession(session);

        if (request.initialQuestion() != null && !request.initialQuestion().isBlank()) {
            sendMessage(userId, session.getId(), new SendChatMessageRequest(request.initialQuestion()));
        } else {
            chatMapper.insertCustomerServiceMessage(userId, "客服会话已创建", "你已发起客服会话，可以继续咨询优惠券、订单、评论与推荐原因。", session.getId());
        }
        return getSession(userId, session.getId());
    }

    public ChatSessionResponse getSession(Long userId, Long sessionId) {
        ChatSessionRecord session = requireSession(userId, sessionId);
        return new ChatSessionResponse(
                session.id(),
                session.status(),
                readContext(session.contextPayload()),
                chatMapper.findMessagesBySessionId(sessionId).stream().map(this::toMessageItem).toList(),
                session.transferStatus(),
                format(session.closedAt())
        );
    }

    @Transactional
    public ChatReplyResponse sendMessage(Long userId, Long sessionId, SendChatMessageRequest request) {
        ChatSessionRecord session = requireOpenSession(userId, sessionId);
        ChatSessionContext context = readContext(session.contextPayload());
        LocalDateTime now = LocalDateTime.now();

        ChatMessageEntity userMessage = new ChatMessageEntity();
        userMessage.setSessionId(sessionId);
        userMessage.setSenderType("USER");
        userMessage.setMessageType("TEXT");
        userMessage.setContent(request.content().trim());
        userMessage.setSenderId(userId);
        userMessage.setReplyStatus("SUCCESS");
        chatMapper.insertMessage(userMessage);

        // 生成回复：优先 smartlife-ai，失败降级规则客服（约束 C4/C5）。
        // 事务、落库、审计逻辑保持不变——仅此段委托给 SmartLifeAiChatDelegate。
        // delegate 内部完成 AI 调用、结果映射、DEGRADED 降级与 ai_tool_call_log 审计。
        AiReplyOutcome outcome = aiChatDelegate.reply(sessionId, userId, context, request.content());
        ToolExecutionResult result = outcome.result();
        if (outcome.escalated()) {
            // smartlife-ai 触发转人工（escalated=true），复用现有 transfer 落库路径。
            markTransferPending(sessionId, outcome.escalationReason());
        }

        ChatMessageEntity replyMessage = new ChatMessageEntity();
        replyMessage.setSessionId(sessionId);
        replyMessage.setSenderType("AI");
        replyMessage.setMessageType(result.messageType());
        replyMessage.setContent(result.content());
        replyMessage.setStructuredPayload(writeJson(result.cards()));
        replyMessage.setReplyStatus(result.fallbackUsed() ? "FALLBACK" : "SUCCESS");
        replyMessage.setToolName(result.toolName());
        chatMapper.insertMessage(replyMessage);
        chatMapper.updateLastMessageAt(sessionId, now);
        chatMapper.insertCustomerServiceMessage(userId, "客服回复了你", result.content(), sessionId);

        List<ChatMessageRecord> messages = chatMapper.findMessagesBySessionId(sessionId);
        ChatMessageRecord lastMessage = messages.get(messages.size() - 1);
        return new ChatReplyResponse(toMessageItem(lastMessage), result.fallbackUsed(), result.fallbackReason());
    }

    @Transactional
    public ChatSessionResponse transfer(Long userId, Long sessionId, TransferChatSessionRequest request) {
        ChatSessionRecord session = requireSession(userId, sessionId);
        LocalDateTime now = LocalDateTime.now();
        chatMapper.updateSessionTransfer(sessionId, "TRANSFERRED", "PENDING", normalizeReason(request == null ? null : request.reason(), "用户请求转人工"), now);

        ChatMessageEntity systemMessage = new ChatMessageEntity();
        systemMessage.setSessionId(sessionId);
        systemMessage.setSenderType("SYSTEM");
        systemMessage.setMessageType("TEXT");
        systemMessage.setContent("已为你记录转人工请求，当前会话历史会保留，后续可继续查看。");
        systemMessage.setReplyStatus("SUCCESS");
        chatMapper.insertMessage(systemMessage);
        chatMapper.insertCustomerServiceMessage(userId, "客服已转人工", "你的问题已转入人工处理队列，当前会话会继续保留。", sessionId);
        return getSession(userId, sessionId);
    }

    /**
     * smartlife-ai 触发 escalated=true 时的转人工落库（集成设计 §3.4）。
     *
     * <p>复用与 {@link #transfer} 相同的落库路径（updateSessionTransfer + SYSTEM 消息），
     * 只是触发方从用户变成 AI，且在 sendMessage 事务内调用、不单独返回会话。
     */
    private void markTransferPending(Long sessionId, String reason) {
        chatMapper.updateSessionTransfer(sessionId, "TRANSFERRED", "PENDING",
                normalizeReason(reason, "smartlife-ai 建议转人工"), LocalDateTime.now());

        ChatMessageEntity systemMessage = new ChatMessageEntity();
        systemMessage.setSessionId(sessionId);
        systemMessage.setSenderType("SYSTEM");
        systemMessage.setMessageType("TEXT");
        systemMessage.setContent("已为你记录转人工请求，当前会话历史会保留，后续可继续查看。");
        systemMessage.setReplyStatus("SUCCESS");
        chatMapper.insertMessage(systemMessage);
    }

    @Transactional
    public ChatSessionResponse close(Long userId, Long sessionId, CloseChatSessionRequest request) {
        requireSession(userId, sessionId);
        chatMapper.closeSession(sessionId, "CLOSED", normalizeReason(request == null ? null : request.reason(), "用户主动关闭会话"), LocalDateTime.now());
        return getSession(userId, sessionId);
    }

    private ChatSessionRecord requireSession(Long userId, Long sessionId) {
        ChatSessionRecord session = chatMapper.findSessionById(sessionId);
        if (session == null) {
            throw new BusinessException(ErrorCode.CHAT_SESSION_NOT_FOUND, "客服会话不存在");
        }
        if (!session.userId().equals(userId)) {
            throw new BusinessException(ErrorCode.CHAT_SESSION_FORBIDDEN, "无权访问当前客服会话");
        }
        return session;
    }

    private ChatSessionRecord requireOpenSession(Long userId, Long sessionId) {
        ChatSessionRecord session = requireSession(userId, sessionId);
        if ("CLOSED".equals(session.status())) {
            throw new BusinessException(ErrorCode.CHAT_SESSION_CLOSED, "当前会话已关闭");
        }
        return session;
    }

    private ChatSessionContext buildContext(Long userId, Long merchantId, Long orderId, String sourcePage) {
        String merchantName = null;
        String orderNo = null;
        if (merchantId != null) {
            MerchantCardResponse merchant = merchantMapper.findCardById(merchantId);
            if (merchant == null) {
                throw new BusinessException(ErrorCode.NOT_FOUND, "商户不存在");
            }
            merchantName = merchant.getName();
        }
        if (orderId != null) {
            OrderRecord order = orderMapper.findById(orderId) == null ? null : orderMapper.findRecordByOrderNo(orderMapper.findById(orderId).getOrderNo());
            if (order == null || !order.userId().equals(userId)) {
                throw new BusinessException(ErrorCode.NOT_FOUND, "订单不存在");
            }
            orderNo = order.orderNo();
            if (merchantId == null) {
                MerchantCardResponse merchant = merchantMapper.findCardById(order.merchantId());
                merchantId = order.merchantId();
                merchantName = merchant == null ? null : merchant.getName();
            }
        }
        return new ChatSessionContext(merchantId, merchantName, orderId, orderNo, sourcePage == null ? "APP" : sourcePage);
    }

    private ChatMessageItemResponse toMessageItem(ChatMessageRecord record) {
        return new ChatMessageItemResponse(
                record.id(),
                record.senderType(),
                record.messageType(),
                record.content(),
                readCards(record.structuredPayload()),
                record.toolName(),
                record.replyStatus(),
                format(record.createdAt())
        );
    }

    private ChatSessionContext readContext(String payload) {
        if (payload == null || payload.isBlank()) {
            return new ChatSessionContext(null, null, null, null, "APP");
        }
        try {
            return objectMapper.readValue(payload, ChatSessionContext.class);
        } catch (JsonProcessingException exception) {
            return new ChatSessionContext(null, null, null, null, "APP");
        }
    }

    private List<ChatCardPayload> readCards(String payload) {
        if (payload == null || payload.isBlank()) {
            return List.of();
        }
        try {
            return objectMapper.readValue(payload, new TypeReference<List<ChatCardPayload>>() {
            });
        } catch (JsonProcessingException exception) {
            return List.of();
        }
    }

    private String writeJson(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException exception) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "客服上下文序列化失败");
        }
    }

    private void writeToolLog(
            Long sessionId,
            String traceId,
            String toolName,
            Object requestPayload,
            Object responsePayload,
            String status,
            long latencyMs,
            boolean fallbackUsed,
            String errorMessage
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

    private String normalizeReason(String reason, String fallback) {
        return reason == null || reason.isBlank() ? fallback : reason.trim();
    }

    private String format(LocalDateTime value) {
        return value == null ? null : value.format(FORMATTER);
    }
}

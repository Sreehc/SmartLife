package com.smartlife.modules.chat.service;

import com.smartlife.modules.chat.dto.ChatSessionContext;
import com.smartlife.modules.chat.dto.ChatToolIntent;
import com.smartlife.modules.chat.dto.ToolExecutionRequest;
import com.smartlife.modules.chat.dto.ToolExecutionResult;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class ChatHostService {

    private final ChatMcpClient chatMcpClient;
    private final FaqToolServer faqToolServer;

    public ChatHostService(ChatMcpClient chatMcpClient, FaqToolServer faqToolServer) {
        this.chatMcpClient = chatMcpClient;
        this.faqToolServer = faqToolServer;
    }

    public ToolExecutionResult reply(Long sessionId, Long userId, ChatSessionContext context, String content) {
        ChatToolIntent intent = resolveIntent(context, content);
        if (intent == null) {
            return faqToolServer.unsupported(content);
        }
        String traceId = "chat-" + UUID.randomUUID();
        ToolExecutionRequest request = new ToolExecutionRequest(
                sessionId,
                userId,
                traceId,
                intent.toolName(),
                intent.arguments(),
                context
        );
        return chatMcpClient.execute(request);
    }

    public ToolExecutionResult fallback(String toolName, String content) {
        return faqToolServer.fallback(toolName, content);
    }

    private ChatToolIntent resolveIntent(ChatSessionContext context, String content) {
        String question = content == null ? "" : content.trim().toLowerCase(Locale.ROOT);
        Map<String, Object> arguments = new LinkedHashMap<>();
        if (context != null && context.merchantId() != null) {
            arguments.put("merchantId", context.merchantId());
        }
        if (context != null && context.orderNo() != null) {
            arguments.put("orderNo", context.orderNo());
        }

        if (question.contains("售后") || question.contains("退款")) {
            return new ChatToolIntent("create_after_sale_ticket", arguments);
        }
        if (question.contains("订单") || question.contains("核销码") || question.contains("支付")) {
            return new ChatToolIntent("get_order_status", arguments);
        }
        if (question.contains("优惠") || question.contains("券") || question.contains("秒杀")) {
            return new ChatToolIntent("list_coupons", arguments);
        }
        if (question.contains("评论") || question.contains("口碑") || question.contains("评分")) {
            return new ChatToolIntent("summarize_reviews", arguments);
        }
        if (question.contains("榜单")) {
            return new ChatToolIntent("list_rankings", arguments);
        }
        if (question.contains("攻略")) {
            return new ChatToolIntent("search_posts", arguments);
        }
        if (question.contains("推荐") || question.contains("为什么") || question.contains("适合")) {
            if (context != null && context.merchantId() != null) {
                return new ChatToolIntent("query_merchant", arguments);
            }
            return new ChatToolIntent("list_rankings", arguments);
        }
        return null;
    }
}

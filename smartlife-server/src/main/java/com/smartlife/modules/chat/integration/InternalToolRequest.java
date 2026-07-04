package com.smartlife.modules.chat.integration;

import java.util.Map;

/**
 * smartlife-ai 回调 SmartLife 内部工具接口的统一请求体（集成设计 §5.2）。
 *
 * <p>{@code userId} 由 SmartLife 发起对话时注入、smartlife-ai 全程透传（约束 C1），
 * 服务端据此做资源归属校验，LLM 不得伪造。{@code arguments} 为工具参数
 * （如 orderNo / merchantId / keyword），由 {@link com.smartlife.modules.chat.service.ChatMcpClient}
 * 的白名单校验后分发。
 */
public record InternalToolRequest(
        Long userId,
        Long sessionId,
        Long merchantId,
        Long orderId,
        String orderNo,
        Map<String, Object> arguments
) {
}

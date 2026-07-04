package com.smartlife.modules.chat.integration;

import com.smartlife.modules.chat.dto.ToolExecutionResult;

/**
 * {@link SmartLifeAiChatDelegate#reply} 的返回包装。
 *
 * <p>在现有 {@link ToolExecutionResult}（供落库 chat_message 复用）之外，额外携带
 * 两个由本次集成引入的信号，供 {@code ChatService} 决策，但不侵入共享的
 * {@code ToolExecutionResult} 结构：
 * <ul>
 *   <li>{@code escalated}：smartlife-ai 是否触发转人工（对应其 escalated=true）。</li>
 *   <li>{@code callStatus}：写入 {@code ai_tool_call_log.call_status} 的状态，取值
 *       {@code SUCCESS} / {@code DEGRADED} / {@code FAILED}（约束 C6，DEGRADED 为本次新增枚举）。</li>
 * </ul>
 */
public record AiReplyOutcome(
        ToolExecutionResult result,
        boolean escalated,
        String escalationReason,
        String callStatus
) {
}

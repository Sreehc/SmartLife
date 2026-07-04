package com.smartlife.modules.chat.integration;

/**
 * smartlife-ai 整体不可用（超时、连接失败、5xx、熔断打开）时抛出。
 *
 * <p>由 {@code ChatService.sendMessage} 捕获后回落到规则客服（约束 C5）。
 * 这与 smartlife-ai 内部自身降级（仍返回正常响应、fallbackUsed=true）不同——
 * 本异常代表 SmartLife 侧拿不到任何 AI 响应，需走 DEGRADED 路径。
 */
public class SmartLifeAiUnavailableException extends RuntimeException {

    public SmartLifeAiUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }

    public SmartLifeAiUnavailableException(String message) {
        super(message);
    }
}

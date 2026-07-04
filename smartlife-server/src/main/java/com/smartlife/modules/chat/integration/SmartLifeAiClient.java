package com.smartlife.modules.chat.integration;

import com.smartlife.config.SmartLifeProperties;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * smartlife-ai /chat 的 HTTP 客户端（集成设计 §3.1）。
 *
 * <p>职责：
 * <ul>
 *   <li>调用 smartlife-ai 的 {@code POST /chat}，带内部 token 头（约束 C1/C2）。</li>
 *   <li>connect/read 超时可配置（LLM 响应慢，read 给足）。</li>
 *   <li>超时/连接失败/非 2xx → 抛 {@link SmartLifeAiUnavailableException}，由
 *       {@code ChatService} 捕获后降级到规则客服（约束 C5）。</li>
 *   <li>自研简单熔断：连续失败达阈值后短路直接抛异常，避免每次都等超时；
 *       冷却时间过后半开试探。</li>
 * </ul>
 */
@Component
public class SmartLifeAiClient {

    private static final Logger log = LoggerFactory.getLogger(SmartLifeAiClient.class);

    private final SmartLifeProperties.SmartLifeAi config;
    private final RestClient restClient;

    // ── 简单熔断器状态 ──────────────────────────────────────────────
    private final AtomicInteger consecutiveFailures = new AtomicInteger(0);
    private final AtomicLong openUntilEpochMs = new AtomicLong(0);

    public SmartLifeAiClient(SmartLifeProperties properties) {
        this.config = properties.getSmartlifeAi();

        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofMillis(config.getConnectTimeoutMs()));
        factory.setReadTimeout(Duration.ofMillis(config.getReadTimeoutMs()));

        this.restClient = RestClient.builder()
                .baseUrl(config.getBaseUrl())
                .requestFactory(factory)
                .build();
    }

    /**
     * 调用 smartlife-ai 生成智能回复。
     *
     * @throws SmartLifeAiUnavailableException smartlife-ai 不可用（含熔断打开、超时、5xx）
     */
    public SmartLifeAiChatResponse chat(SmartLifeAiChatRequest request) {
        if (isCircuitOpen()) {
            throw new SmartLifeAiUnavailableException("smartlife-ai 熔断打开，直接降级");
        }
        try {
            SmartLifeAiChatResponse response = restClient.post()
                    .uri("/chat")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("X-Internal-Token", config.getInternalToken())
                    .body(request)
                    .retrieve()
                    .body(SmartLifeAiChatResponse.class);
            if (response == null) {
                throw new SmartLifeAiUnavailableException("smartlife-ai 返回空响应");
            }
            onSuccess();
            return response;
        } catch (SmartLifeAiUnavailableException ex) {
            throw ex;
        } catch (Exception ex) {
            onFailure();
            throw new SmartLifeAiUnavailableException("调用 smartlife-ai 失败: " + ex.getMessage(), ex);
        }
    }

    // ── 熔断器逻辑 ──────────────────────────────────────────────────

    private boolean isCircuitOpen() {
        long openUntil = openUntilEpochMs.get();
        if (openUntil == 0) {
            return false;
        }
        if (System.currentTimeMillis() >= openUntil) {
            // 冷却结束，半开：允许一次试探（清零 openUntil，失败会再次打开）
            openUntilEpochMs.set(0);
            return false;
        }
        return true;
    }

    private void onSuccess() {
        consecutiveFailures.set(0);
        openUntilEpochMs.set(0);
    }

    private void onFailure() {
        int failures = consecutiveFailures.incrementAndGet();
        if (failures >= config.getCircuitBreaker().getFailureThreshold()) {
            openUntilEpochMs.set(System.currentTimeMillis() + config.getCircuitBreaker().getOpenDurationMs());
            log.warn("smartlife-ai 连续失败 {} 次，熔断打开 {}ms", failures,
                    config.getCircuitBreaker().getOpenDurationMs());
        }
    }
}

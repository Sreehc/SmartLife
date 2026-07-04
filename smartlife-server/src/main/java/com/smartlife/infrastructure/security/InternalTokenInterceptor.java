package com.smartlife.infrastructure.security;

import com.smartlife.config.SmartLifeProperties;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 内部接口鉴权拦截器（集成设计 §8.1）。
 *
 * <p>对 {@code /internal/**} 前缀的接口，强制校验请求头 {@code X-Internal-Token} 与
 * 配置的共享内部 token 一致（约束 C1/C2）。这些接口不走 JWT（无 {@code @CurrentUser}），
 * 仅供 smartlife-ai 在内网回调，公网不应可达（由 Nginx/安全组进一步限制）。
 *
 * <p>token 未配置（空）时拒绝所有内部调用，避免误开放。
 */
@Component
public class InternalTokenInterceptor implements HandlerInterceptor {

    public static final String INTERNAL_PATH_PREFIX = "/internal/";
    private static final String TOKEN_HEADER = "X-Internal-Token";

    private final SmartLifeProperties.SmartLifeAi config;

    public InternalTokenInterceptor(SmartLifeProperties properties) {
        this.config = properties.getSmartlifeAi();
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String expected = config.getInternalToken();
        String provided = request.getHeader(TOKEN_HEADER);
        if (expected == null || expected.isBlank() || !expected.equals(provided)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return false;
        }
        return true;
    }
}

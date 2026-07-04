package com.smartlife.infrastructure.security;

import com.smartlife.common.AuthenticatedUser;
import com.smartlife.common.BusinessException;
import com.smartlife.common.annotation.CurrentUser;
import com.smartlife.common.error.AuthErrorCode;
import com.smartlife.modules.auth.service.AuthService;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthTokenInterceptor implements HandlerInterceptor {

    public static final String AUTHENTICATED_USER_ATTRIBUTE = "smartlife.authenticatedUser";

    private final AuthService authService;

    public AuthTokenInterceptor(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }

        boolean requiresCurrentUser = java.util.Arrays.stream(handlerMethod.getMethodParameters())
                .anyMatch(parameter -> parameter.hasParameterAnnotation(CurrentUser.class));

        if (!requiresCurrentUser) {
            return true;
        }

        String authorization = request.getHeader("Authorization");
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw new BusinessException(AuthErrorCode.TOKEN_EXPIRED.getErrorCode(), AuthErrorCode.TOKEN_EXPIRED.getMessage());
        }

        String token = authorization.substring("Bearer ".length());
        Claims claims = authService.parseAccessToken(token);
        AuthenticatedUser authenticatedUser = new AuthenticatedUser(
                Long.valueOf(claims.getSubject()),
                claims.get("role", String.class)
        );
        request.setAttribute(AUTHENTICATED_USER_ATTRIBUTE, authenticatedUser);
        return true;
    }
}

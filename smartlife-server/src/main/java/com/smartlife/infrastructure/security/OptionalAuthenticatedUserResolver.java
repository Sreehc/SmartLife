package com.smartlife.infrastructure.security;

import com.smartlife.modules.auth.service.AuthService;
import io.jsonwebtoken.Claims;
import org.springframework.stereotype.Component;

@Component
public class OptionalAuthenticatedUserResolver {

    private final AuthService authService;

    public OptionalAuthenticatedUserResolver(AuthService authService) {
        this.authService = authService;
    }

    public Long resolveUserId(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            return null;
        }

        try {
            Claims claims = authService.parseAccessToken(authorizationHeader.substring("Bearer ".length()));
            return Long.valueOf(claims.getSubject());
        } catch (RuntimeException exception) {
            return null;
        }
    }
}

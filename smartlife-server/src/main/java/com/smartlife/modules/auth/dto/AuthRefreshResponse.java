package com.smartlife.modules.auth.dto;

public record AuthRefreshResponse(
        String accessToken,
        String refreshToken,
        long expiresIn
) {
}

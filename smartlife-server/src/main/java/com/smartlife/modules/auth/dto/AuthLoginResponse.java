package com.smartlife.modules.auth.dto;

import com.smartlife.modules.user.dto.UserProfileResponse;

public record AuthLoginResponse(
        String accessToken,
        String refreshToken,
        long expiresIn,
        UserProfileResponse user
) {
}

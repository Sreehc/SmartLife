package com.smartlife.modules.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record AuthRefreshRequest(
        @NotBlank(message = "refreshToken is required")
        String refreshToken
) {
}

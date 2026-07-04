package com.smartlife.modules.auth.dto;

public record AuthSendCodeResponse(
        boolean sent,
        String debugCode
) {
}

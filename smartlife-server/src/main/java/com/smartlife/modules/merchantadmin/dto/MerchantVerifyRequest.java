package com.smartlife.modules.merchantadmin.dto;

import jakarta.validation.constraints.NotBlank;

public record MerchantVerifyRequest(
        @NotBlank(message = "verifyCode 不能为空")
        String verifyCode
) {
}

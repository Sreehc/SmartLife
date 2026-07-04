package com.smartlife.modules.order.dto;

import jakarta.validation.constraints.NotBlank;

public record OrderAfterSaleRequest(
        @NotBlank(message = "售后原因不能为空")
        String reason
) {
}

package com.smartlife.modules.order.dto;

import jakarta.validation.constraints.NotNull;

public record OrderCreateRequest(
        @NotNull(message = "claimId 不能为空")
        Long claimId
) {
}

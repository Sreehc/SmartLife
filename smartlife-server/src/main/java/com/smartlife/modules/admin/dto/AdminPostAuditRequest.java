package com.smartlife.modules.admin.dto;

import jakarta.validation.constraints.NotBlank;

public record AdminPostAuditRequest(
        @NotBlank(message = "status 不能为空")
        String status,
        String reason
) {
}

package com.smartlife.modules.chat.dto;

import jakarta.validation.constraints.NotBlank;

public record SendChatMessageRequest(
        @NotBlank(message = "消息内容不能为空")
        String content
) {
}

package com.smartlife.modules.content.dto;

import jakarta.validation.constraints.NotBlank;

public record PostMediaRequest(
        @NotBlank(message = "mediaType 不能为空") String mediaType,
        @NotBlank(message = "mediaUrl 不能为空") String mediaUrl,
        String coverUrl
) {
}

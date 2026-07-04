package com.smartlife.modules.content.dto;

public record PostMediaResponse(
        String mediaType,
        String mediaUrl,
        String coverUrl
) {
}

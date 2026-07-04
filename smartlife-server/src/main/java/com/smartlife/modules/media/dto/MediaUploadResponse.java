package com.smartlife.modules.media.dto;

public record MediaUploadResponse(
        String mediaType,
        String mediaUrl,
        String coverUrl
) {
}

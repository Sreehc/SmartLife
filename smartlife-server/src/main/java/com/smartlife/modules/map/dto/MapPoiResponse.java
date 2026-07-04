package com.smartlife.modules.map.dto;

public record MapPoiResponse(
        Long merchantId,
        String name,
        double score,
        double lat,
        double lng,
        String categoryIcon
) {
}

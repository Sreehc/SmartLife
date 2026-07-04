package com.smartlife.modules.lbs.dto;

public record CityInfoResponse(
        Long id,
        String name,
        String code,
        boolean isHot
) {
}

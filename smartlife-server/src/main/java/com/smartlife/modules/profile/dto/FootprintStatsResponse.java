package com.smartlife.modules.profile.dto;

public record FootprintStatsResponse(
        int countryCount,
        int cityCount,
        int checkinCount
) {
}

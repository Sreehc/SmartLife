package com.smartlife.modules.home.dto;

public record BenefitCardResponse(
        Long id,
        String title,
        String subtitle,
        String highlight,
        String merchantId
) {
}

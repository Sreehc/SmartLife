package com.smartlife.modules.search.dto;

public record SearchSuggestItemResponse(
        String type,
        String keyword,
        Long merchantId,
        Long districtId,
        Long categoryId
) {
}

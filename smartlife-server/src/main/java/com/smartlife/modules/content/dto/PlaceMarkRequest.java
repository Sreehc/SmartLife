package com.smartlife.modules.content.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record PlaceMarkRequest(
        @NotNull(message = "merchantId 不能为空") Long merchantId,
        @NotNull(message = "cityId 不能为空") Long cityId,
        Long districtId,
        @NotBlank(message = "title 不能为空") String title,
        @NotBlank(message = "content 不能为空") String content,
        List<PostMediaRequest> mediaList
) {
}

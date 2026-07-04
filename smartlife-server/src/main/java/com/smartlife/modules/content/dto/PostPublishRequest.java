package com.smartlife.modules.content.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record PostPublishRequest(
        @NotBlank(message = "postType 不能为空") String postType,
        @NotBlank(message = "title 不能为空") String title,
        @NotBlank(message = "content 不能为空") String content,
        @NotNull(message = "cityId 不能为空") Long cityId,
        Long districtId,
        String status,
        List<PostMediaRequest> mediaList,
        List<Long> merchantIds,
        List<Long> topicIds,
        String placeNote
) {
}

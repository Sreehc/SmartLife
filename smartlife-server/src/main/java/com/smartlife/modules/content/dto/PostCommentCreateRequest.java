package com.smartlife.modules.content.dto;

import jakarta.validation.constraints.NotBlank;

public record PostCommentCreateRequest(
        @NotBlank(message = "评论内容不能为空") String content
) {
}

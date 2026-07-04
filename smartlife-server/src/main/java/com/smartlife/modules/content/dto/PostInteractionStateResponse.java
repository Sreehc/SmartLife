package com.smartlife.modules.content.dto;

public record PostInteractionStateResponse(
        boolean liked,
        boolean favorited,
        boolean followedAuthor
) {
}

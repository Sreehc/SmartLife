package com.smartlife.modules.creator.dto;

public record CreatorNetworkItemResponse(
        Long userId,
        String nickname,
        String avatar,
        String bio,
        Integer level,
        Integer fansCount,
        Integer followCount,
        boolean isFollowing
) {
}

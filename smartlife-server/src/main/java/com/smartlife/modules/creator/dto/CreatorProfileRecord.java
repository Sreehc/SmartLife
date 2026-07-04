package com.smartlife.modules.creator.dto;

public record CreatorProfileRecord(
        Long userId,
        String nickname,
        String avatar,
        String bio,
        String backgroundImage,
        Integer level,
        Integer growthValue,
        Integer fansCount,
        Integer followCount,
        Integer likeReceivedCount,
        String tasteProfileSummary
) {
}

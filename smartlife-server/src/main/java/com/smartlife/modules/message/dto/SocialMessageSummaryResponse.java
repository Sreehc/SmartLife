package com.smartlife.modules.message.dto;

public record SocialMessageSummaryResponse(
        int likeCount,
        int favoriteCount,
        int helpfulCount,
        int commentMentionCount,
        int newFollowerCount
) {
}

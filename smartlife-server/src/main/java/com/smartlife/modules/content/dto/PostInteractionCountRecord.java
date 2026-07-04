package com.smartlife.modules.content.dto;

public record PostInteractionCountRecord(
        int fansCount,
        int followCount,
        int likeReceivedCount
) {
}

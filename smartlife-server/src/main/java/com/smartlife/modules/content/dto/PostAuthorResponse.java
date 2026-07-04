package com.smartlife.modules.content.dto;

import com.smartlife.modules.creator.dto.BadgeInfoResponse;
import java.util.List;

public record PostAuthorResponse(
        Long id,
        String nickname,
        String avatar,
        String bio,
        Integer level,
        Integer growthValue,
        List<BadgeInfoResponse> badges,
        Integer fansCount,
        Integer followCount
) {
}

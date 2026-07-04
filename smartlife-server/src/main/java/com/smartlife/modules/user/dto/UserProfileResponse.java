package com.smartlife.modules.user.dto;

import com.smartlife.modules.lbs.dto.CityInfoResponse;
import com.smartlife.modules.user.entity.UserEntity;

public record UserProfileResponse(
        Long id,
        String nickname,
        String avatar,
        String mobileMasked,
        String emailMasked,
        CityInfoResponse defaultCity
) {
    public static UserProfileResponse from(UserEntity user) {
        return new UserProfileResponse(
                user.getId(),
                user.getNickname(),
                user.getAvatar(),
                user.getMobile() == null ? null : maskMobile(user.getMobile()),
                user.getEmail() == null ? null : maskEmail(user.getEmail()),
                null
        );
    }

    public UserProfileResponse withDefaultCity(CityInfoResponse defaultCity) {
        return new UserProfileResponse(id, nickname, avatar, mobileMasked, emailMasked, defaultCity);
    }

    private static String maskMobile(String mobile) {
        if (mobile.length() < 7) {
            return mobile;
        }
        return mobile.substring(0, 3) + "****" + mobile.substring(mobile.length() - 4);
    }

    private static String maskEmail(String email) {
        String[] parts = email.split("@");
        if (parts.length != 2) {
            return email;
        }
        String prefix = parts[0];
        if (prefix.length() <= 2) {
            return prefix.charAt(0) + "***@" + parts[1];
        }
        return prefix.substring(0, 2) + "***@" + parts[1];
    }
}

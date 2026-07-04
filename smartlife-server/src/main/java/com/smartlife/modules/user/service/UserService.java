package com.smartlife.modules.user.service;

import com.smartlife.common.BusinessException;
import com.smartlife.common.ErrorCode;
import com.smartlife.modules.lbs.dto.CityInfoResponse;
import com.smartlife.modules.lbs.mapper.CityMapper;
import com.smartlife.modules.user.dto.UserProfileResponse;
import com.smartlife.modules.user.entity.UserEntity;
import com.smartlife.modules.user.mapper.UserMapper;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserMapper userMapper;
    private final CityMapper cityMapper;

    public UserService(UserMapper userMapper, CityMapper cityMapper) {
        this.userMapper = userMapper;
        this.cityMapper = cityMapper;
    }

    public UserProfileResponse getCurrentUser(Long userId) {
        UserEntity user = userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "用户不存在");
        }

        UserProfileResponse profile = UserProfileResponse.from(user);
        if (user.getDefaultCityId() == null) {
            return profile;
        }

        CityInfoResponse city = cityMapper.findById(user.getDefaultCityId());
        return profile.withDefaultCity(city);
    }
}

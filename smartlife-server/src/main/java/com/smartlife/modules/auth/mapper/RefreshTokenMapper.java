package com.smartlife.modules.auth.mapper;

import com.smartlife.modules.auth.entity.UserRefreshTokenEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface RefreshTokenMapper {

    int insert(UserRefreshTokenEntity entity);

    UserRefreshTokenEntity findActiveByTokenHash(@Param("tokenHash") String tokenHash);

    int revokeByTokenHash(@Param("tokenHash") String tokenHash);

    int revokeByUserId(@Param("userId") Long userId);
}

package com.smartlife.modules.user.mapper;

import com.smartlife.modules.user.entity.UserEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserMapper {

    UserEntity findByEmail(@Param("email") String email);

    UserEntity findById(@Param("id") Long id);

    int insert(UserEntity entity);

    Long findDefaultCityIdByCode(@Param("code") String code);
}

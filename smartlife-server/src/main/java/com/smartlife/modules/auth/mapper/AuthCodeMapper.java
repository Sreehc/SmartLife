package com.smartlife.modules.auth.mapper;

import com.smartlife.modules.auth.entity.EmailLoginCodeEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface AuthCodeMapper {

    EmailLoginCodeEntity findLatestByEmail(@Param("email") String email);

    int insert(EmailLoginCodeEntity entity);

    int updateAsUsed(@Param("id") Long id);

    int updateAsExpired(@Param("id") Long id);
}

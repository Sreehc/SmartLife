package com.smartlife.modules.order.mapper;

import com.smartlife.modules.order.entity.VerificationRecordEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface VerificationRecordMapper {

    int insert(VerificationRecordEntity entity);
}

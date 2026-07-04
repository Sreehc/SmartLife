package com.smartlife.modules.lbs.mapper;

import com.smartlife.modules.lbs.dto.DistrictInfoResponse;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface DistrictMapper {

    List<DistrictInfoResponse> findByCityId(@Param("cityId") Long cityId);
}

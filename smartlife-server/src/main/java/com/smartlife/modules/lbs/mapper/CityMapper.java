package com.smartlife.modules.lbs.mapper;

import com.smartlife.modules.lbs.dto.CityInfoResponse;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface CityMapper {

    List<CityInfoResponse> findHotCities();

    CityInfoResponse findById(@Param("id") Long id);

    CityInfoResponse findByCode(@Param("code") String code);
}

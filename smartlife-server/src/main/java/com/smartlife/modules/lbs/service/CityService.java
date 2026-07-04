package com.smartlife.modules.lbs.service;

import com.smartlife.common.BusinessException;
import com.smartlife.common.ErrorCode;
import com.smartlife.config.SmartLifeProperties;
import com.smartlife.modules.lbs.dto.CityInfoResponse;
import com.smartlife.modules.lbs.dto.DistrictInfoResponse;
import com.smartlife.modules.lbs.mapper.CityMapper;
import com.smartlife.modules.lbs.mapper.DistrictMapper;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CityService {

    private final CityMapper cityMapper;
    private final DistrictMapper districtMapper;
    private final SmartLifeProperties properties;

    public CityService(CityMapper cityMapper, DistrictMapper districtMapper, SmartLifeProperties properties) {
        this.cityMapper = cityMapper;
        this.districtMapper = districtMapper;
        this.properties = properties;
    }

    public List<CityInfoResponse> getHotCities() {
        return cityMapper.findHotCities();
    }

    public List<DistrictInfoResponse> getDistricts(Long cityId) {
        ensureCityExists(cityId);
        return districtMapper.findByCityId(cityId);
    }

    public CityInfoResponse resolveCurrentCity(double lat, double lng) {
        if (lat < -90 || lat > 90 || lng < -180 || lng > 180) {
            throw new BusinessException(ErrorCode.INVALID_ARGUMENT, "定位参数无效");
        }

        if (lat > 30.8 && lat < 31.4 && lng > 121.0 && lng < 121.9) {
            return cityMapper.findByCode("SH");
        }
        if (lat > 29.8 && lat < 30.5 && lng > 119.8 && lng < 120.4) {
            return cityMapper.findByCode("HZ");
        }

        CityInfoResponse defaultCity = cityMapper.findByCode(properties.getLocation().getDefaultCityCode());
        if (defaultCity == null) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "当前城市暂未开放或无访问权限");
        }
        return defaultCity;
    }

    private void ensureCityExists(Long cityId) {
        if (cityMapper.findById(cityId) == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "城市不存在");
        }
    }
}

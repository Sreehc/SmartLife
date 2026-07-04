package com.smartlife.modules.lbs.controller;

import com.smartlife.common.ApiResponse;
import com.smartlife.modules.lbs.dto.CityInfoResponse;
import com.smartlife.modules.lbs.dto.DistrictInfoResponse;
import com.smartlife.modules.lbs.service.CityService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/cities")
public class CityController {

    private final CityService cityService;

    public CityController(CityService cityService) {
        this.cityService = cityService;
    }

    @GetMapping("/hot")
    public ApiResponse<List<CityInfoResponse>> hotCities() {
        return ApiResponse.success(cityService.getHotCities());
    }

    @GetMapping("/{cityId}/districts")
    public ApiResponse<List<DistrictInfoResponse>> districts(@PathVariable Long cityId) {
        return ApiResponse.success(cityService.getDistricts(cityId));
    }

    @GetMapping("/current")
    public ApiResponse<CityInfoResponse> currentCity(
            @RequestParam double lat,
            @RequestParam double lng
    ) {
        return ApiResponse.success(cityService.resolveCurrentCity(lat, lng));
    }
}

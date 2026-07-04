package com.smartlife.modules.map.controller;

import com.smartlife.common.ApiResponse;
import com.smartlife.modules.map.dto.MapMerchantDrawerResponse;
import com.smartlife.modules.map.dto.MapPoiResponse;
import com.smartlife.modules.map.service.MapService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/map")
public class MapController {

    private final MapService mapService;

    public MapController(MapService mapService) {
        this.mapService = mapService;
    }

    @GetMapping("/pois")
    public ApiResponse<List<MapPoiResponse>> pois(
            @RequestParam(required = false) Double lat,
            @RequestParam(required = false) Double lng,
            @RequestParam(required = false) String category,
            @RequestParam Long cityId
    ) {
        return ApiResponse.success(mapService.getPois(cityId, category));
    }

    @GetMapping("/pois/{merchantId}/drawer")
    public ApiResponse<MapMerchantDrawerResponse> drawer(@PathVariable Long merchantId) {
        return ApiResponse.success(mapService.getDrawer(merchantId));
    }
}

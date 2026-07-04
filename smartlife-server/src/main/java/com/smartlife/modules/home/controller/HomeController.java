package com.smartlife.modules.home.controller;

import com.smartlife.common.ApiResponse;
import com.smartlife.modules.home.dto.HomeChannelResponse;
import com.smartlife.modules.home.dto.HomeFeedResponse;
import com.smartlife.modules.home.service.HomeService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/home")
public class HomeController {

    private final HomeService homeService;

    public HomeController(HomeService homeService) {
        this.homeService = homeService;
    }

    @GetMapping("/channels")
    public ApiResponse<List<HomeChannelResponse>> channels(
            @RequestParam(required = false, defaultValue = "city") String activeKey
    ) {
        return ApiResponse.success(homeService.getChannels(activeKey));
    }

    @GetMapping("/feed")
    public ApiResponse<HomeFeedResponse> feed(
            @RequestParam Long cityId,
            @RequestParam(required = false, defaultValue = "1") int pageNo,
            @RequestParam(required = false, defaultValue = "10") int pageSize
    ) {
        return ApiResponse.success(homeService.getFeed(cityId, pageNo, pageSize));
    }
}

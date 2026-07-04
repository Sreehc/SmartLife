package com.smartlife.modules.creator.controller;

import com.smartlife.common.ApiResponse;
import com.smartlife.common.AuthenticatedUser;
import com.smartlife.common.annotation.CurrentUser;
import com.smartlife.modules.creator.dto.CreatorNetworkItemResponse;
import com.smartlife.modules.creator.dto.CreatorProfileDetailResponse;
import com.smartlife.modules.creator.dto.FollowActionResponse;
import com.smartlife.modules.creator.service.CreatorService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/creators")
public class CreatorController {

    private final CreatorService creatorService;

    public CreatorController(CreatorService creatorService) {
        this.creatorService = creatorService;
    }

    @PostMapping("/{userId}/follow")
    public ApiResponse<FollowActionResponse> follow(
            @CurrentUser AuthenticatedUser authenticatedUser,
            @PathVariable Long userId
    ) {
        return ApiResponse.success(creatorService.toggleFollow(authenticatedUser.userId(), userId));
    }

    @GetMapping("/{userId}")
    public ApiResponse<CreatorProfileDetailResponse> profile(
            @PathVariable Long userId,
            @RequestHeader(value = "Authorization", required = false) String authorization
    ) {
        return ApiResponse.success(creatorService.getProfile(userId, authorization));
    }

    @GetMapping("/{userId}/follows")
    public ApiResponse<List<CreatorNetworkItemResponse>> follows(
            @PathVariable Long userId,
            @RequestHeader(value = "Authorization", required = false) String authorization
    ) {
        return ApiResponse.success(creatorService.getFollows(userId, authorization));
    }

    @GetMapping("/{userId}/fans")
    public ApiResponse<List<CreatorNetworkItemResponse>> fans(
            @PathVariable Long userId,
            @RequestHeader(value = "Authorization", required = false) String authorization
    ) {
        return ApiResponse.success(creatorService.getFans(userId, authorization));
    }
}

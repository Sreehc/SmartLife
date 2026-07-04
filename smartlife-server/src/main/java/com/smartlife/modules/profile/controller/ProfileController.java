package com.smartlife.modules.profile.controller;

import com.smartlife.common.ApiResponse;
import com.smartlife.common.AuthenticatedUser;
import com.smartlife.common.annotation.CurrentUser;
import com.smartlife.modules.profile.dto.FavoriteMerchantItemResponse;
import com.smartlife.modules.profile.dto.FavoritePostItemResponse;
import com.smartlife.modules.profile.dto.ProfileDashboardResponse;
import com.smartlife.modules.profile.dto.ProfileInsightsResponse;
import com.smartlife.modules.profile.dto.UserGrowthInfoResponse;
import com.smartlife.modules.profile.dto.UserReviewItemResponse;
import com.smartlife.modules.profile.service.ProfileService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping("/favorites/merchants")
    public ApiResponse<List<FavoriteMerchantItemResponse>> favoriteMerchants(@CurrentUser AuthenticatedUser authenticatedUser) {
        return ApiResponse.success(profileService.getFavoriteMerchants(authenticatedUser.userId()));
    }

    @GetMapping("/favorites/posts")
    public ApiResponse<List<FavoritePostItemResponse>> favoritePosts(@CurrentUser AuthenticatedUser authenticatedUser) {
        return ApiResponse.success(profileService.getFavoritePosts(authenticatedUser.userId()));
    }

    @GetMapping("/users/me/dashboard")
    public ApiResponse<ProfileDashboardResponse> dashboard(@CurrentUser AuthenticatedUser authenticatedUser) {
        return ApiResponse.success(profileService.getDashboard(authenticatedUser.userId()));
    }

    @GetMapping("/users/me/profile-insights")
    public ApiResponse<ProfileInsightsResponse> profileInsights(@CurrentUser AuthenticatedUser authenticatedUser) {
        return ApiResponse.success(profileService.getInsights(authenticatedUser.userId()));
    }

    @GetMapping("/users/me/growth")
    public ApiResponse<UserGrowthInfoResponse> growth(@CurrentUser AuthenticatedUser authenticatedUser) {
        return ApiResponse.success(profileService.getGrowth(authenticatedUser.userId()));
    }

    @GetMapping("/users/me/reviews")
    public ApiResponse<List<UserReviewItemResponse>> myReviews(@CurrentUser AuthenticatedUser authenticatedUser) {
        return ApiResponse.success(profileService.getMyReviews(authenticatedUser.userId()));
    }
}

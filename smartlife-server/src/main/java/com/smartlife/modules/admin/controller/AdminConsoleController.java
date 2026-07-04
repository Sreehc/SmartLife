package com.smartlife.modules.admin.controller;

import com.smartlife.common.ApiResponse;
import com.smartlife.common.AuthenticatedUser;
import com.smartlife.common.annotation.CurrentUser;
import com.smartlife.modules.admin.dto.AdminChatConfigRequest;
import com.smartlife.modules.admin.dto.AdminChatConfigResponse;
import com.smartlife.modules.admin.dto.AdminConfigActionResponse;
import com.smartlife.modules.admin.dto.AdminCouponItemResponse;
import com.smartlife.modules.admin.dto.AdminCouponStatusRequest;
import com.smartlife.modules.admin.dto.AdminGrowthConfigRequest;
import com.smartlife.modules.admin.dto.AdminGrowthConfigResponse;
import com.smartlife.modules.admin.dto.AdminPostAuditRequest;
import com.smartlife.modules.admin.dto.AdminPostReviewItemResponse;
import com.smartlife.modules.admin.dto.AdminRankingConfigItemResponse;
import com.smartlife.modules.admin.dto.AdminRankingUpdateRequest;
import com.smartlife.modules.admin.dto.AdminReviewAuditItemResponse;
import com.smartlife.modules.admin.dto.AdminUserItemResponse;
import com.smartlife.modules.admin.service.AdminConsoleService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminConsoleController {

    private final AdminConsoleService adminConsoleService;

    public AdminConsoleController(AdminConsoleService adminConsoleService) {
        this.adminConsoleService = adminConsoleService;
    }

    @GetMapping("/users")
    public ApiResponse<List<AdminUserItemResponse>> users(@CurrentUser AuthenticatedUser authenticatedUser) {
        return ApiResponse.success(adminConsoleService.listUsers(authenticatedUser.userId()));
    }

    @GetMapping("/coupons")
    public ApiResponse<List<AdminCouponItemResponse>> coupons(@CurrentUser AuthenticatedUser authenticatedUser) {
        return ApiResponse.success(adminConsoleService.listCoupons(authenticatedUser.userId()));
    }

    @PostMapping("/coupons/{couponId}/status")
    public ApiResponse<AdminConfigActionResponse> updateCouponStatus(
            @CurrentUser AuthenticatedUser authenticatedUser,
            @PathVariable Long couponId,
            @Valid @RequestBody AdminCouponStatusRequest request
    ) {
        return ApiResponse.success(adminConsoleService.updateCouponStatus(authenticatedUser.userId(), couponId, request));
    }

    @GetMapping("/reviews")
    public ApiResponse<List<AdminReviewAuditItemResponse>> reviews(@CurrentUser AuthenticatedUser authenticatedUser) {
        return ApiResponse.success(adminConsoleService.listReviews(authenticatedUser.userId()));
    }

    @PostMapping("/reviews/{reviewId}/audit")
    public ApiResponse<AdminConfigActionResponse> auditReview(
            @CurrentUser AuthenticatedUser authenticatedUser,
            @PathVariable Long reviewId,
            @Valid @RequestBody AdminPostAuditRequest request
    ) {
        return ApiResponse.success(adminConsoleService.auditReview(authenticatedUser.userId(), reviewId, request));
    }

    @GetMapping("/posts")
    public ApiResponse<List<AdminPostReviewItemResponse>> posts(@CurrentUser AuthenticatedUser authenticatedUser) {
        return ApiResponse.success(adminConsoleService.listPosts(authenticatedUser.userId()));
    }

    @PostMapping("/posts/{postId}/audit")
    public ApiResponse<AdminConfigActionResponse> auditPost(
            @CurrentUser AuthenticatedUser authenticatedUser,
            @PathVariable Long postId,
            @Valid @RequestBody AdminPostAuditRequest request
    ) {
        return ApiResponse.success(adminConsoleService.auditPost(authenticatedUser.userId(), postId, request));
    }

    @GetMapping("/rankings")
    public ApiResponse<List<AdminRankingConfigItemResponse>> rankings(@CurrentUser AuthenticatedUser authenticatedUser) {
        return ApiResponse.success(adminConsoleService.listRankings(authenticatedUser.userId()));
    }

    @PutMapping("/rankings/{boardId}")
    public ApiResponse<AdminConfigActionResponse> updateRanking(
            @CurrentUser AuthenticatedUser authenticatedUser,
            @PathVariable Long boardId,
            @RequestBody AdminRankingUpdateRequest request
    ) {
        return ApiResponse.success(adminConsoleService.updateRanking(authenticatedUser.userId(), boardId, request));
    }

    @GetMapping("/growth/config")
    public ApiResponse<AdminGrowthConfigResponse> growthConfig(@CurrentUser AuthenticatedUser authenticatedUser) {
        return ApiResponse.success(adminConsoleService.getGrowthConfig(authenticatedUser.userId()));
    }

    @PutMapping("/growth/config")
    public ApiResponse<AdminGrowthConfigResponse> updateGrowthConfig(
            @CurrentUser AuthenticatedUser authenticatedUser,
            @RequestBody AdminGrowthConfigRequest request
    ) {
        return ApiResponse.success(adminConsoleService.updateGrowthConfig(authenticatedUser.userId(), request));
    }

    @GetMapping("/chat/config")
    public ApiResponse<AdminChatConfigResponse> chatConfig(@CurrentUser AuthenticatedUser authenticatedUser) {
        return ApiResponse.success(adminConsoleService.getChatConfig(authenticatedUser.userId()));
    }

    @PutMapping("/chat/config")
    public ApiResponse<AdminChatConfigResponse> updateChatConfig(
            @CurrentUser AuthenticatedUser authenticatedUser,
            @RequestBody AdminChatConfigRequest request
    ) {
        return ApiResponse.success(adminConsoleService.updateChatConfig(authenticatedUser.userId(), request));
    }
}

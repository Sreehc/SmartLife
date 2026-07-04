package com.smartlife.modules.merchantadmin.controller;

import com.smartlife.common.ApiResponse;
import com.smartlife.common.AuthenticatedUser;
import com.smartlife.common.annotation.CurrentUser;
import com.smartlife.modules.merchantadmin.dto.MerchantAdminActionResponse;
import com.smartlife.modules.merchantadmin.dto.MerchantAdminCouponCreateRequest;
import com.smartlife.modules.merchantadmin.dto.MerchantAdminCouponItemResponse;
import com.smartlife.modules.merchantadmin.dto.MerchantAdminPostItemResponse;
import com.smartlife.modules.merchantadmin.dto.MerchantAdminReviewItemResponse;
import com.smartlife.modules.merchantadmin.dto.MerchantVerifyRecordItemResponse;
import com.smartlife.modules.merchantadmin.service.MerchantAdminConsoleService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/merchant-admin")
public class MerchantAdminConsoleController {

    private final MerchantAdminConsoleService merchantAdminConsoleService;

    public MerchantAdminConsoleController(MerchantAdminConsoleService merchantAdminConsoleService) {
        this.merchantAdminConsoleService = merchantAdminConsoleService;
    }

    @GetMapping("/coupons")
    public ApiResponse<List<MerchantAdminCouponItemResponse>> coupons(@CurrentUser AuthenticatedUser authenticatedUser) {
        return ApiResponse.success(merchantAdminConsoleService.listCoupons(authenticatedUser.userId()));
    }

    @PostMapping("/coupons")
    public ApiResponse<MerchantAdminActionResponse> createCoupon(
            @CurrentUser AuthenticatedUser authenticatedUser,
            @RequestBody MerchantAdminCouponCreateRequest request
    ) {
        return ApiResponse.success(merchantAdminConsoleService.createCoupon(authenticatedUser.userId(), request));
    }

    @PostMapping("/coupons/{couponId}/status")
    public ApiResponse<MerchantAdminActionResponse> updateCouponStatus(
            @CurrentUser AuthenticatedUser authenticatedUser,
            @PathVariable Long couponId,
            @RequestParam String status
    ) {
        return ApiResponse.success(merchantAdminConsoleService.updateCouponStatus(authenticatedUser.userId(), couponId, status));
    }

    @GetMapping("/reviews")
    public ApiResponse<List<MerchantAdminReviewItemResponse>> reviews(@CurrentUser AuthenticatedUser authenticatedUser) {
        return ApiResponse.success(merchantAdminConsoleService.listReviews(authenticatedUser.userId()));
    }

    @GetMapping("/posts")
    public ApiResponse<List<MerchantAdminPostItemResponse>> posts(@CurrentUser AuthenticatedUser authenticatedUser) {
        return ApiResponse.success(merchantAdminConsoleService.listPosts(authenticatedUser.userId()));
    }

    @GetMapping("/verify-records")
    public ApiResponse<List<MerchantVerifyRecordItemResponse>> verifyRecords(@CurrentUser AuthenticatedUser authenticatedUser) {
        return ApiResponse.success(merchantAdminConsoleService.listVerifyRecords(authenticatedUser.userId()));
    }
}

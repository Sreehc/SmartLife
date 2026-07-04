package com.smartlife.modules.coupon.controller;

import com.smartlife.common.ApiResponse;
import com.smartlife.common.AuthenticatedUser;
import com.smartlife.common.annotation.CurrentUser;
import com.smartlife.modules.coupon.dto.CouponClaimResponse;
import com.smartlife.modules.coupon.dto.CouponDetailResponse;
import com.smartlife.modules.coupon.service.CouponService;
import com.smartlife.modules.merchant.dto.CouponCardResponse;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class CouponController {

    private final CouponService couponService;

    public CouponController(CouponService couponService) {
        this.couponService = couponService;
    }

    @GetMapping("/merchants/{merchantId}/coupons")
    public ApiResponse<List<CouponCardResponse>> merchantCoupons(@PathVariable Long merchantId) {
        return ApiResponse.success(couponService.getMerchantCoupons(merchantId));
    }

    @GetMapping("/coupons/{couponId}")
    public ApiResponse<CouponDetailResponse> couponDetail(@PathVariable Long couponId) {
        return ApiResponse.success(couponService.getCouponDetail(couponId));
    }

    @PostMapping("/coupons/{couponId}/claim")
    public ApiResponse<CouponClaimResponse> claimCoupon(
            @PathVariable Long couponId,
            @CurrentUser AuthenticatedUser authenticatedUser
    ) {
        return ApiResponse.success(couponService.claimCoupon(couponId, authenticatedUser.userId()));
    }
}

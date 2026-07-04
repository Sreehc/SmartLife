package com.smartlife.modules.merchant.controller;

import com.smartlife.common.ApiResponse;
import com.smartlife.infrastructure.security.OptionalAuthenticatedUserResolver;
import com.smartlife.modules.merchant.dto.MerchantCardResponse;
import com.smartlife.modules.merchant.dto.MerchantDetailResponse;
import com.smartlife.modules.merchant.dto.MerchantReviewResponse;
import com.smartlife.modules.merchant.dto.MerchantReviewSummaryResponse;
import com.smartlife.modules.merchant.service.MerchantService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class MerchantController {

    private final MerchantService merchantService;
    private final OptionalAuthenticatedUserResolver optionalAuthenticatedUserResolver;

    public MerchantController(MerchantService merchantService, OptionalAuthenticatedUserResolver optionalAuthenticatedUserResolver) {
        this.merchantService = merchantService;
        this.optionalAuthenticatedUserResolver = optionalAuthenticatedUserResolver;
    }

    @GetMapping("/merchants")
    public ApiResponse<List<MerchantCardResponse>> search(
            @RequestParam(required = false) Long cityId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long districtId,
            @RequestParam(required = false) String priceRange,
            @RequestParam(required = false, defaultValue = "recommend") String sort,
            @RequestParam(required = false, defaultValue = "1") int pageNo,
            @RequestParam(required = false, defaultValue = "10") int pageSize
    ) {
        return ApiResponse.success(
                merchantService.search(cityId, keyword, districtId, categoryId, priceRange, sort, pageNo, pageSize)
        );
    }

    @GetMapping("/merchants/{merchantId}")
    public ApiResponse<MerchantDetailResponse> detail(
            @PathVariable Long merchantId,
            @org.springframework.web.bind.annotation.RequestHeader(value = "Authorization", required = false) String authorization
    ) {
        return ApiResponse.success(merchantService.getDetail(merchantId, optionalAuthenticatedUserResolver.resolveUserId(authorization)));
    }

    @GetMapping("/merchants/{merchantId}/review-summary")
    public ApiResponse<MerchantReviewSummaryResponse> reviewSummary(@PathVariable Long merchantId) {
        return ApiResponse.success(merchantService.getReviewSummary(merchantId));
    }

    @GetMapping("/merchants/{merchantId}/reviews")
    public ApiResponse<List<MerchantReviewResponse>> reviews(@PathVariable Long merchantId) {
        return ApiResponse.success(merchantService.getReviews(merchantId));
    }
}

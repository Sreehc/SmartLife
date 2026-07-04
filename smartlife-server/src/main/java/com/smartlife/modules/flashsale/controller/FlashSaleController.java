package com.smartlife.modules.flashsale.controller;

import com.smartlife.common.ApiResponse;
import com.smartlife.common.AuthenticatedUser;
import com.smartlife.common.annotation.CurrentUser;
import com.smartlife.infrastructure.security.OptionalAuthenticatedUserResolver;
import com.smartlife.modules.flashsale.dto.FlashSalePurchaseResponse;
import com.smartlife.modules.flashsale.dto.FlashSaleStockResponse;
import com.smartlife.modules.flashsale.dto.FlashSaleTaskResultResponse;
import com.smartlife.modules.flashsale.service.FlashSaleService;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class FlashSaleController {

    private final FlashSaleService flashSaleService;
    private final OptionalAuthenticatedUserResolver optionalAuthenticatedUserResolver;

    public FlashSaleController(
            FlashSaleService flashSaleService,
            OptionalAuthenticatedUserResolver optionalAuthenticatedUserResolver
    ) {
        this.flashSaleService = flashSaleService;
        this.optionalAuthenticatedUserResolver = optionalAuthenticatedUserResolver;
    }

    @GetMapping("/flash-sale/{couponId}/stock")
    public ApiResponse<FlashSaleStockResponse> stock(
            @PathVariable Long couponId,
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader
    ) {
        Long userId = optionalAuthenticatedUserResolver.resolveUserId(authorizationHeader);
        return ApiResponse.success(flashSaleService.getStockStatus(couponId, userId));
    }

    @PostMapping("/flash-sale/{couponId}/purchase")
    public ApiResponse<FlashSalePurchaseResponse> purchase(
            @PathVariable Long couponId,
            @CurrentUser AuthenticatedUser authenticatedUser
    ) {
        return ApiResponse.success(flashSaleService.purchase(couponId, authenticatedUser.userId()));
    }

    @GetMapping("/flash-sale/purchases/{taskNo}")
    public ApiResponse<FlashSaleTaskResultResponse> taskResult(
            @PathVariable String taskNo,
            @CurrentUser AuthenticatedUser authenticatedUser
    ) {
        return ApiResponse.success(flashSaleService.getTaskResult(taskNo, authenticatedUser.userId()));
    }
}

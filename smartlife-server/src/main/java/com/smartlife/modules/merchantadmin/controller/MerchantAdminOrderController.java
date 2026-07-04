package com.smartlife.modules.merchantadmin.controller;

import com.smartlife.common.ApiResponse;
import com.smartlife.common.AuthenticatedUser;
import com.smartlife.common.annotation.CurrentUser;
import com.smartlife.modules.merchantadmin.dto.MerchantVerifyRequest;
import com.smartlife.modules.merchantadmin.dto.MerchantVerifyResponse;
import com.smartlife.modules.merchantadmin.service.MerchantVerifyService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/merchant-admin/orders")
public class MerchantAdminOrderController {

    private final MerchantVerifyService merchantVerifyService;

    public MerchantAdminOrderController(MerchantVerifyService merchantVerifyService) {
        this.merchantVerifyService = merchantVerifyService;
    }

    @PostMapping("/verify")
    public ApiResponse<MerchantVerifyResponse> verify(
            @CurrentUser AuthenticatedUser authenticatedUser,
            @Valid @RequestBody MerchantVerifyRequest request
    ) {
        return ApiResponse.success(merchantVerifyService.verify(authenticatedUser.userId(), request));
    }
}

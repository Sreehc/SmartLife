package com.smartlife.modules.merchantadmin.controller;

import com.smartlife.common.ApiResponse;
import com.smartlife.modules.auth.dto.AuthLoginRequest;
import com.smartlife.modules.auth.dto.AuthLoginResponse;
import com.smartlife.modules.auth.dto.AuthSendCodeRequest;
import com.smartlife.modules.auth.dto.AuthSendCodeResponse;
import com.smartlife.modules.merchantadmin.service.MerchantAdminAuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/merchant-admin/auth")
public class MerchantAdminAuthController {

    private final MerchantAdminAuthService merchantAdminAuthService;

    public MerchantAdminAuthController(MerchantAdminAuthService merchantAdminAuthService) {
        this.merchantAdminAuthService = merchantAdminAuthService;
    }

    @PostMapping("/send-code")
    public ApiResponse<AuthSendCodeResponse> sendCode(@Valid @RequestBody AuthSendCodeRequest request) {
        return ApiResponse.success(merchantAdminAuthService.sendCode(request.email()));
    }

    @PostMapping("/login")
    public ApiResponse<AuthLoginResponse> login(@Valid @RequestBody AuthLoginRequest request) {
        return ApiResponse.success(merchantAdminAuthService.login(request));
    }
}

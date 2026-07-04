package com.smartlife.modules.admin.controller;

import com.smartlife.common.ApiResponse;
import com.smartlife.modules.admin.service.AdminAuthService;
import com.smartlife.modules.auth.dto.AuthLoginRequest;
import com.smartlife.modules.auth.dto.AuthLoginResponse;
import com.smartlife.modules.auth.dto.AuthSendCodeRequest;
import com.smartlife.modules.auth.dto.AuthSendCodeResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/auth")
public class AdminAuthController {

    private final AdminAuthService adminAuthService;

    public AdminAuthController(AdminAuthService adminAuthService) {
        this.adminAuthService = adminAuthService;
    }

    @PostMapping("/send-code")
    public ApiResponse<AuthSendCodeResponse> sendCode(@Valid @RequestBody AuthSendCodeRequest request) {
        return ApiResponse.success(adminAuthService.sendCode(request.email()));
    }

    @PostMapping("/login")
    public ApiResponse<AuthLoginResponse> login(@Valid @RequestBody AuthLoginRequest request) {
        return ApiResponse.success(adminAuthService.login(request));
    }
}

package com.smartlife.modules.auth.controller;

import com.smartlife.common.ApiResponse;
import com.smartlife.modules.auth.dto.AuthLoginRequest;
import com.smartlife.modules.auth.dto.AuthLoginResponse;
import com.smartlife.modules.auth.dto.AuthRefreshRequest;
import com.smartlife.modules.auth.dto.AuthRefreshResponse;
import com.smartlife.modules.auth.dto.AuthSendCodeRequest;
import com.smartlife.modules.auth.dto.AuthSendCodeResponse;
import com.smartlife.modules.auth.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/send-code")
    public ApiResponse<AuthSendCodeResponse> sendCode(@Valid @RequestBody AuthSendCodeRequest request) {
        return ApiResponse.success(authService.sendCode(request.email()));
    }

    @PostMapping("/login")
    public ApiResponse<AuthLoginResponse> login(@Valid @RequestBody AuthLoginRequest request) {
        return ApiResponse.success(authService.login(request));
    }

    @PostMapping("/refresh")
    public ApiResponse<AuthRefreshResponse> refresh(@Valid @RequestBody AuthRefreshRequest request) {
        return ApiResponse.success(authService.refresh(request.refreshToken()));
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(@RequestBody(required = false) AuthRefreshRequest request) {
        authService.logout(request == null ? null : request.refreshToken());
        return ApiResponse.success();
    }
}

package com.smartlife.modules.admin.service;

import com.smartlife.common.BusinessException;
import com.smartlife.common.ErrorCode;
import com.smartlife.config.SmartLifeProperties;
import com.smartlife.modules.admin.mapper.AdminMapper;
import com.smartlife.modules.auth.dto.AuthLoginRequest;
import com.smartlife.modules.auth.dto.AuthLoginResponse;
import com.smartlife.modules.auth.dto.AuthSendCodeResponse;
import com.smartlife.modules.auth.service.AuthService;
import org.springframework.stereotype.Service;

@Service
public class AdminAuthService {

    private final AuthService authService;
    private final AdminMapper adminMapper;
    private final SmartLifeProperties properties;

    public AdminAuthService(AuthService authService, AdminMapper adminMapper, SmartLifeProperties properties) {
        this.authService = authService;
        this.adminMapper = adminMapper;
        this.properties = properties;
    }

    public AuthSendCodeResponse sendCode(String email) {
        return authService.sendCode(email);
    }

    public AuthLoginResponse login(AuthLoginRequest request) {
        AuthLoginResponse response = authService.loginAsRole(request, "ADMIN");
        if (!properties.getAdmin().getDefaultAdminEmail().equalsIgnoreCase(request.email())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "当前账号无运营后台权限");
        }
        if (adminMapper.findActiveAdminByUserId(response.user().id()) == null) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "当前账号无运营后台权限");
        }
        return response;
    }
}

package com.smartlife.modules.merchantadmin.service;

import com.smartlife.common.BusinessException;
import com.smartlife.common.ErrorCode;
import com.smartlife.modules.auth.dto.AuthLoginRequest;
import com.smartlife.modules.auth.dto.AuthLoginResponse;
import com.smartlife.modules.auth.dto.AuthSendCodeResponse;
import com.smartlife.modules.auth.service.AuthService;
import com.smartlife.modules.merchantadmin.dto.MerchantOperatorEntity;
import com.smartlife.modules.merchantadmin.mapper.MerchantAdminMapper;
import org.springframework.stereotype.Service;

@Service
public class MerchantAdminAuthService {

    private final AuthService authService;
    private final MerchantAdminMapper merchantAdminMapper;

    public MerchantAdminAuthService(AuthService authService, MerchantAdminMapper merchantAdminMapper) {
        this.authService = authService;
        this.merchantAdminMapper = merchantAdminMapper;
    }

    public AuthSendCodeResponse sendCode(String email) {
        return authService.sendCode(email);
    }

    public AuthLoginResponse login(AuthLoginRequest request) {
        AuthLoginResponse response = authService.loginAsRole(request, "MERCHANT");
        MerchantOperatorEntity operator = merchantAdminMapper.findActiveOperatorByUserId(response.user().id());
        if (operator == null) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "当前账号无商家后台权限");
        }
        return response;
    }
}

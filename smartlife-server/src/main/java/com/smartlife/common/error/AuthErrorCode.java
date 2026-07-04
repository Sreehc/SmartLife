package com.smartlife.common.error;

import com.smartlife.common.ErrorCode;

public enum AuthErrorCode {
    INVALID_EMAIL(ErrorCode.INVALID_ARGUMENT, "邮箱格式错误"),
    CODE_INVALID(ErrorCode.INVALID_ARGUMENT, "验证码错误"),
    CODE_EXPIRED(ErrorCode.INVALID_ARGUMENT, "验证码已过期"),
    CODE_SEND_TOO_FREQUENT(ErrorCode.CONFLICT, "请求过于频繁，请稍后再试"),
    ACCOUNT_BLOCKED(ErrorCode.FORBIDDEN, "账号已被禁用"),
    TOKEN_EXPIRED(ErrorCode.UNAUTHORIZED, "登录状态已失效，请重新登录");

    private final ErrorCode errorCode;
    private final String message;

    AuthErrorCode(ErrorCode errorCode, String message) {
        this.errorCode = errorCode;
        this.message = message;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }

    public String getMessage() {
        return message;
    }
}

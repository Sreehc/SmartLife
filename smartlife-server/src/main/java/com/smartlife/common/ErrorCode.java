package com.smartlife.common;

public enum ErrorCode {
    SUCCESS(0, "success"),
    UNAUTHORIZED(40101, "unauthorized"),
    FORBIDDEN(40301, "forbidden"),
    NOT_FOUND(40401, "resource not found"),
    CONFLICT(40901, "conflict"),
    STOCK_INSUFFICIENT(40902, "insufficient stock"),
    FLASH_SALE_DUPLICATED(40911, "duplicate flash sale purchase"),
    FLASH_SALE_STOCK_INSUFFICIENT(40912, "flash sale stock insufficient"),
    FLASH_SALE_NOT_AVAILABLE(40913, "flash sale not available"),
    ORDER_PROCESSING(40914, "order processing"),
    CHAT_SESSION_FORBIDDEN(40321, "chat session forbidden"),
    CHAT_SESSION_NOT_FOUND(40421, "chat session not found"),
    CHAT_SESSION_CLOSED(40921, "chat session closed"),
    CHAT_INVALID_ARGUMENT(42221, "chat invalid request"),
    INVALID_ARGUMENT(42201, "invalid request parameters"),
    VERIFY_CODE_INVALID(42211, "verify code invalid"),
    AI_SERVICE_UNAVAILABLE(50021, "ai service unavailable"),
    AI_TOOL_FALLBACK(50022, "ai tool fallback"),
    SYSTEM_ERROR(50001, "system error");

    private final int code;
    private final String defaultMessage;

    ErrorCode(int code, String defaultMessage) {
        this.code = code;
        this.defaultMessage = defaultMessage;
    }

    public int getCode() {
        return code;
    }

    public String getDefaultMessage() {
        return defaultMessage;
    }
}

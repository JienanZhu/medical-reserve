package com.cloud.common.api;

public enum ErrorCode {
    OK("0"),
    INVALID_REQUEST("400"),
    UNAUTHORIZED("401"),
    NOT_FOUND("404"),
    CONFLICT("409"),
    SERVER_ERROR("500");

    private final String code;

    ErrorCode(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}

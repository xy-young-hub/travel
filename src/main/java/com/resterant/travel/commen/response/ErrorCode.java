package com.resterant.travel.commen.response;


public enum ErrorCode {

    SUCCESS(200, "SUCCESS"),

    SYSTEM_ERROR(500, "SYSTEM_ERROR"),

    PARAM_INVALID(40001, "PARAM_INVALID"),

    USER_NOT_FOUND(40002, "USER_NOT_FOUND"),
    PASSWORD_ERROR(40003, "PASSWORD_ERROR"),

    AI_NOT_FOUND(41001, "AI_NOT_FOUND"),

    CHAT_NOT_FOUND(42001, "CHAT_NOT_FOUND");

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

    @Override
    public String toString() {
        return "ErrorCode{" +
                "code=" + code +
                ", defaultMessage='" + defaultMessage + '\'' +
                '}';
    }
}

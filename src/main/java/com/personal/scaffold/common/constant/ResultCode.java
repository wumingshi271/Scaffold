package com.personal.scaffold.common.constant;

import lombok.Getter;

/**
 * 返回码
 */
@Getter
public enum ResultCode {
    SUCCESS(20000, "操作成功"),
    PARAM_ERROR(40000, "参数校验失败"),
    SYSTEM_ERROR(50000, "系统异常"),
    BUSINESS_ERROR(60000, "业务异常"),
    USER_NOT_EXIST(60001, "用户不存在"),
    USER_ALREADY_EXIST(60002, "用户已存在");

    private final int code;
    private final String message;

    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}

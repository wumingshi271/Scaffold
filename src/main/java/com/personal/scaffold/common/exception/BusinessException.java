package com.personal.scaffold.common.exception;

import com.personal.scaffold.common.constant.ResultCode;
import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException{
    private final int code;
    public BusinessException(ResultCode resultCode) {
        super(resultCode.getMessage());
        this.code = resultCode.getCode();
    }
    public BusinessException(String message) {
        super(message);
        this.code = ResultCode.BUSINESS_ERROR.getCode();
    }
}

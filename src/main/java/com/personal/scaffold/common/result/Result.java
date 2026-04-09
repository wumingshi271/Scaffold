package com.personal.scaffold.common.result;

import com.personal.scaffold.common.constant.ResultCode;
import lombok.Data;

import java.io.Serializable;

/**
 * 统一返回类
 * @param <T>
 */
@Data
public class Result<T> implements Serializable {
    private int code;
    private String message;
    private T data;

    private Result() {}
    private Result(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public static <T> Result<T> success() {
        return new Result<>(ResultCode.SUCCESS.getCode(), ResultCode.SUCCESS.getMessage(), null);
    }

    public static <T> Result<T> success(T data) {
        return new Result<>(ResultCode.SUCCESS.getCode(), ResultCode.SUCCESS.getMessage(), data);
    }

    public static <T> Result<T> fail(int code, String message) {
        return new Result<>(code, message, null);
    }

    public static <T> Result<T> fail(ResultCode code) {
        return new Result<>(code.getCode(), code.getMessage(), null);
    }
}

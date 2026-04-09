package com.personal.scaffold.common.exception;

import com.personal.scaffold.common.constant.ResultCode;
import com.personal.scaffold.common.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(BusinessException.class)
    public Result<?> business(BusinessException e) {
        log.error("业务异常{}", e.getMessage());
        return Result.fail(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(BindException.class)
    public Result<?> param(BindException e) {
        List<FieldError> errors = e.getBindingResult().getFieldErrors();
        StringBuilder sb = new StringBuilder();
        errors.forEach(error -> sb.append(error.getField()).append(":").append(error.getDefaultMessage()).append(";"));
        return Result.fail(ResultCode.PARAM_ERROR.getCode(), sb.toString());
    }

    @ExceptionHandler(Exception.class)
    public Result<?> all(Exception e) {
        log.info("系统异常",e);
        return Result.fail(ResultCode.SYSTEM_ERROR);
    }

}

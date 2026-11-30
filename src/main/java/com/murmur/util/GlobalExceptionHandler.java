package com.murmur.util;

import cn.dev33.satoken.exception.NotLoginException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    /**
     * 捕获 Sa-Token 的"未登录"异常，返回 401 风格的提示
     */
    @ExceptionHandler(NotLoginException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)   // 🚀 加这行
    public Result handleNotLogin(NotLoginException e) {
        return Result.error("未登录或登录已过期，请重新登录");
    }

}

package com.murmur.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.murmur.util.Result;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 测试接口（需登录）
 */
@RestController
public class TestController {

    @RequestMapping("/test")
    public Result test() {
        StpUtil.checkLogin();
        return Result.success("Hello");
    }
}

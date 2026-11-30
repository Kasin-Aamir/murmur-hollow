package com.murmur.controller;

import com.murmur.util.Result;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 测试接口
 */
@RestController
public class TestController {

    /**
     * 🚀 简单的测试接口，返回 Hello
     */
    @RequestMapping("/test")
    public Result test() {
        return Result.success("Hello");
    }
}

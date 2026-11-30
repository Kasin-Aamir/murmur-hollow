package com.murmur.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.murmur.service.StatsService;
import com.murmur.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 数据统计接口
 */
@RestController
public class StatsController {

    @Autowired
    private StatsService statsService;

    /**
     * 获取用户总览数据
     */
    @RequestMapping("/stats/overview")
    public Result getOverview() {
        Long userId = StpUtil.getLoginIdAsLong();
        Map<String, Object> data = statsService.getOverview(userId);
        return Result.success("查询成功", data);
    }
}
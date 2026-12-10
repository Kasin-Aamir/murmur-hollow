package com.murmur.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.murmur.service.AdminStatsService;
import com.murmur.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 管理统计（仅 admin 可见）
 */
@Slf4j
@RestController
public class AdminStatsController {

    @Value("${admin.user-id:1}")
    private long adminId;

    @Autowired
    private AdminStatsService adminStatsService;

    @RequestMapping("/admin/stats")
    public Result stats() {
        Long userId = StpUtil.getLoginIdAsLong();

        if (userId == null || userId != adminId) {
            return Result.error("无权访问");
        }

        Map<String, Object> data = adminStatsService.getStats();
        return Result.success("查询成功", data);
    }
}
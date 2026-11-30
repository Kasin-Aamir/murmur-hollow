package com.murmur.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.murmur.service.AdminStatsService;
import com.murmur.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 管理统计（仅 admin 可见）
 */
@Slf4j
@RestController
public class AdminStatsController {

    // 管理员 ID（只有这个用户能看）
    private static final long ADMIN_ID = 1L;

    @Autowired
    private AdminStatsService adminStatsService;

    /**
     * 🚀 全站统计
     */
    @RequestMapping("/admin/stats")
    public Result stats() {
        Long userId = StpUtil.getLoginIdAsLong();

        // 🚀 权限检查：只允许 admin 看
        if (userId == null || userId != ADMIN_ID) {
            return Result.error("无权访问");
        }

        Map<String, Object> data = adminStatsService.getStats();
        return Result.success("查询成功", data);
    }
}
package com.murmur.controller;

import cn.dev33.satoken.stp.StpUtil;

import com.murmur.service.UserMoodService;
import com.murmur.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 心情记录接口
 */
@Slf4j
@RestController
public class UserMoodController {

    @Autowired
    private UserMoodService moodService;

    /**
     * 记录/更新今天的心情
     * 请求体：{ "mood": "happy" }
     */
    @RequestMapping("/mood/record")
    public Result recordMood(@RequestBody Map<String, String> req) {
        Long userId = StpUtil.getLoginIdAsLong();
        String mood = req.get("mood");

        boolean ok = moodService.recordMood(userId, mood);
        if (!ok) {
            return Result.error("心情类型不合法");
        }
        return Result.success("已记录");
    }

    /**
     * 查询今天的心情
     * 返回：{ "mood": "happy" } 或 { "mood": null }
     */
    @RequestMapping("/mood/today")
    public Result getTodayMood() {
        Long userId = StpUtil.getLoginIdAsLong();
        String mood = moodService.getTodayMood(userId);

        Map<String, Object> data = new HashMap<>();
        data.put("mood", mood);

        return Result.success("查询成功", data);
    }
}
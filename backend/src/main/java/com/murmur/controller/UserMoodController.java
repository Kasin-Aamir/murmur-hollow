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
 */
@Slf4j
@RestController
public class UserMoodController {

    @Autowired
    private UserMoodService moodService;

    /**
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
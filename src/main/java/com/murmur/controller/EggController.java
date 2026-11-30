package com.murmur.controller;

import com.murmur.service.EggService;
import com.murmur.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 每日彩蛋
 */
@RestController
public class EggController {

    @Autowired
    private EggService eggService;

    /**
     * 🚀 取今天的彩蛋
     */
    @RequestMapping("/stats/egg")
    public Result egg() {
        Map<String, Object> data = eggService.getTodayEgg();
        return Result.success("查询成功", data);
    }
}
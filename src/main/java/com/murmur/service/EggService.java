package com.murmur.service;

import java.util.Map;

/**
 * 每日彩蛋服务
 */
public interface EggService {

    /**
     * 取今天的彩蛋（已替换变量）
     * 返回：{ content: "今天有 47 个人来过这里。" }
     */
    Map<String, Object> getTodayEgg();
}
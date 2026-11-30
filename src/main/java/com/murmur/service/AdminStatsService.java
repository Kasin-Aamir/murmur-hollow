package com.murmur.service;

import java.util.Map;

/**
 * 管理统计服务
 */
public interface AdminStatsService {

    /**
     * 全站统计：总用户数、今日活跃、今日消息、峰值、30 天明细
     */
    Map<String, Object> getStats();
}
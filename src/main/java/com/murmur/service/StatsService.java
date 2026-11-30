package com.murmur.service;

import java.util.Map;

/**
 * 数据统计服务接口
 * 负责：汇总用户的各种数据指标
 */
public interface StatsService {

    /**
     * 获取用户总览数据
     * 返回：陪伴天数、心情记录数、倾诉轮数、最近 30 天心情分布
     *
     * @param userId 用户ID
     * @return 统计数据
     */
    Map<String, Object> getOverview(Long userId);
}
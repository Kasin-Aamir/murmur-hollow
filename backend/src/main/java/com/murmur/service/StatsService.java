package com.murmur.service;

import java.util.Map;

/**
 */
public interface StatsService {

    /**
     * @param userId 用户ID
     * @return 统计数据
     */
    Map<String, Object> getOverview(Long userId);
}
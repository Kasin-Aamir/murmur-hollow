package com.murmur.service;

/**
 * 心情记录服务接口
 */
public interface UserMoodService {

    /**
     * 记录用户今天的心情（已记录则更新）
     *
     * @param userId 用户ID
     * @param mood   心情类型：happy/calm/sad/angry/tired
     * @return 是否成功
     */
    boolean recordMood(Long userId, String mood);

    /**
     * 查询用户今天的心情
     *
     * @param userId 用户ID
     * @return 心情类型；没记录返回 null
     */
    String getTodayMood(Long userId);
}
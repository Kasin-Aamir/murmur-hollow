package com.murmur.service;

/**
 */
public interface UserMoodService {

    /**
     * @param userId 用户ID
     * @param mood   心情类型：happy/calm/sad/angry/tired
     * @return 是否成功
     */
    boolean recordMood(Long userId, String mood);

    /**
     * @param userId 用户ID
     * @return 心情类型；没记录返回 null
     */
    String getTodayMood(Long userId);
}
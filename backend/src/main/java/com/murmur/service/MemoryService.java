package com.murmur.service;

/**
 */
public interface MemoryService {

    /**
     * @param userId      用户ID
     * @param userMessage 用户刚发的那句话
     */
    void extractAndSave(Long userId, String userMessage);

    /**
     * @param userId 用户ID
     * @return 记忆 Prompt 字符串（可能为空）
     */
    String getMemoryPrompt(Long userId);
}
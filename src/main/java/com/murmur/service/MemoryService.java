package com.murmur.service;

/**
 * 用户记忆服务接口
 * 负责：提取记忆、保存记忆、拼装记忆 Prompt
 */
public interface MemoryService {

    /**
     * 提取并保存记忆（核心方法）
     * 流程：调 AI 提取 -> 解析 JSON -> 更新数据库
     *
     * @param userId      用户ID
     * @param userMessage 用户刚发的那句话
     */
    void extractAndSave(Long userId, String userMessage);

    /**
     * 获取拼装好的记忆 Prompt
     * 每次用户发消息时，把这段文字塞进 System Prompt 里
     *
     * @param userId 用户ID
     * @return 记忆 Prompt 字符串（可能为空）
     */
    String getMemoryPrompt(Long userId);
}
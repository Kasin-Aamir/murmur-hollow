package com.murmur.service;

import java.util.List;
import java.util.Map;

/**
 * 反馈服务
 */
public interface FeedbackService {

    /**
     * 提交反馈
     */
    boolean submit(Long userId, String content, String contact);

    /**
     * 查询反馈列表（管理员用）
     */
    List<Map<String, Object>> listAll();

    /**
     * 标记为已读
     */
    boolean markRead(Long id);

    /**
     * 查询我提交的反馈
     */
    List<Map<String, Object>> listByUser(Long userId);
}
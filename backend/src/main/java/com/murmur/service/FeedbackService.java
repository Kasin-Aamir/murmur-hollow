package com.murmur.service;

import java.util.List;
import java.util.Map;

/**
 */
public interface FeedbackService {

    /**
     */
    boolean submit(Long userId, String content, String contact);

    /**
     */
    List<Map<String, Object>> listAll();

    /**
     */
    boolean markRead(Long id);

    /**
     */
    List<Map<String, Object>> listByUser(Long userId);
}
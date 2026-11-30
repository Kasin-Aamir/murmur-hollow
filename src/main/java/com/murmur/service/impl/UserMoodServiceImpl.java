package com.murmur.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.murmur.entity.UserMood;
import com.murmur.mapper.UserMoodMapper;
import com.murmur.service.UserMoodService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

/**
 * 心情记录服务实现类
 */
@Slf4j
@Service
public class UserMoodServiceImpl implements UserMoodService {

    @Autowired
    private UserMoodMapper moodMapper;

    @Override
    public boolean recordMood(Long userId, String mood) {
        // 校验心情类型合法
        if (!isValidMood(mood)) {
            log.warn("非法心情类型: {}", mood);
            return false;
        }

        LocalDate today = LocalDate.now();

        // 先查今天有没有记录
        UserMood existing = moodMapper.selectOne(new LambdaQueryWrapper<UserMood>()
                .eq(UserMood::getUserId, userId)
                .eq(UserMood::getRecordDate, today));

        if (existing != null) {
            // 今天已经记过 → 更新
            moodMapper.update(null, new LambdaUpdateWrapper<UserMood>()
                    .eq(UserMood::getId, existing.getId())
                    .set(UserMood::getMood, mood));
            log.info("心情更新: userId={}, mood={}", userId, mood);
        } else {
            // 今天第一次记 → 插入
            UserMood record = new UserMood();
            record.setUserId(userId);
            record.setMood(mood);
            record.setRecordDate(today);
            moodMapper.insert(record);
            log.info("心情记录: userId={}, mood={}", userId, mood);
        }

        return true;
    }

    @Override
    public String getTodayMood(Long userId) {
        LocalDate today = LocalDate.now();
        UserMood record = moodMapper.selectOne(new LambdaQueryWrapper<UserMood>()
                .eq(UserMood::getUserId, userId)
                .eq(UserMood::getRecordDate, today));

        if (record == null) {
            return null;
        }
        return record.getMood();
    }

    /**
     * 校验心情类型是否合法
     */
    private boolean isValidMood(String mood) {
        if (mood == null) {
            return false;
        }
        if ("happy".equals(mood)) return true;
        if ("calm".equals(mood)) return true;
        if ("sad".equals(mood)) return true;
        if ("angry".equals(mood)) return true;
        if ("tired".equals(mood)) return true;
        return false;
    }
}
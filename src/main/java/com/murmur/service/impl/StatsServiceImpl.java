package com.murmur.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.murmur.entity.Message;
import com.murmur.entity.UserMood;
import com.murmur.entity.Users;
import com.murmur.mapper.UserMoodMapper;
import com.murmur.service.MessageService;
import com.murmur.service.StatsService;
import com.murmur.service.UsersService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 数据统计服务实现
 */
@Slf4j
@Service
public class StatsServiceImpl implements StatsService {

    @Autowired
    private UsersService usersService;

    @Autowired
    private UserMoodMapper moodMapper;

    @Autowired
    private MessageService messageService;

    @Override
    public Map<String, Object> getOverview(Long userId) {
        Map<String, Object> result = new HashMap<>();

        // ============ 1. 陪伴天数 ============
        Users user = usersService.getById(userId);
        long days = 1;
        if (user != null && user.getRegisterTime() != null) {
            LocalDateTime reg = user.getRegisterTime();
            days = ChronoUnit.DAYS.between(reg.toLocalDate(), LocalDate.now()) + 1;
        }
        result.put("days", days);

        // ============ 2. 心情记录数 ============
        Integer  moodCount = moodMapper.selectCount(new LambdaQueryWrapper<UserMood>()
                .eq(UserMood::getUserId, userId));
        result.put("moodCount", moodCount == null ? 0 : moodCount);

        // ============ 3. 倾诉轮数（用户发给 AI 的消息条数） ============
        Integer  chatCount = messageService.count(new LambdaQueryWrapper<Message>()
                .eq(Message::getFromUserId, userId)
                .eq(Message::getToUserId, -1L));
        result.put("chatCount", chatCount == null ? 0 : chatCount);

        // ============ 4. 最近 30 天心情分布 ============
        LocalDate since = LocalDate.now().minusDays(30);
        List<UserMood> recentMoods = moodMapper.selectList(new LambdaQueryWrapper<UserMood>()
                .eq(UserMood::getUserId, userId)
                .ge(UserMood::getRecordDate, since)
                .orderByAsc(UserMood::getRecordDate));

        // 统计每种心情的次数
        Map<String, Integer> moodDist = new HashMap<>();
        moodDist.put("happy", 0);
        moodDist.put("calm", 0);
        moodDist.put("sad", 0);
        moodDist.put("angry", 0);
        moodDist.put("tired", 0);
        for (UserMood m : recentMoods) {
            String key = m.getMood();
            if (moodDist.containsKey(key)) {
                moodDist.put(key, moodDist.get(key) + 1);
            }
        }
        result.put("moodDist", moodDist);

        // ============ 5. 最近 30 天心情日历数据 ============
        // 结构：[{date: "2026-10-12", mood: "happy"}, ...]
        List<Map<String, String>> moodCalendar = new ArrayList<>();
        for (UserMood m : recentMoods) {
            Map<String, String> item = new HashMap<>();
            item.put("date", m.getRecordDate().toString());
            item.put("mood", m.getMood());
            moodCalendar.add(item);
        }
        result.put("moodCalendar", moodCalendar);

        log.info("统计完成: userId={}, days={}, moods={}, chats={}",
                userId, days, moodCount, chatCount);
        return result;
    }
}
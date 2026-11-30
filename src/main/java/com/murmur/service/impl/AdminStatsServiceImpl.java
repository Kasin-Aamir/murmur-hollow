package com.murmur.service.impl;

import com.murmur.entity.Users;
import com.murmur.mapper.MessageMapper;
import com.murmur.mapper.UserMoodMapper;
import com.murmur.service.AdminStatsService;
import com.murmur.service.UsersService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理统计服务实现
 */
@Slf4j
@Service
public class AdminStatsServiceImpl implements AdminStatsService {

    @Autowired
    private UsersService usersService;

    @Autowired
    private MessageMapper messageMapper;

    @Autowired
    private UserMoodMapper userMoodMapper;

    @Override
    public Map<String, Object> getStats() {
        Map<String, Object> result = new HashMap<>();

        // ============================================
        // ① 总用户数
        // ============================================
        long totalUsers = usersService.count();
        result.put("totalUsers", totalUsers);

        // ============================================
        // ② 最近 30 天，每天的活跃和消息
        // ============================================
        List<Map<String, Object>> raw = messageMapper.getDailyStats();
        List<Map<String, Object>> daily = new ArrayList<>();
        for (Map<String, Object> row : raw) {
            Map<String, Object> item = new HashMap<>();
            item.put("date", String.valueOf(row.get("date")));
            item.put("active", ((Number) row.get("active")).intValue());
            item.put("msgs", ((Number) row.get("msgs")).intValue());
            daily.add(item);
        }
        result.put("daily", daily);

        // ============================================
        // ③ 今日数据
        // ============================================
        String today = LocalDate.now().toString();
        int todayActive = 0;
        int todayMsgs = 0;
        for (Map<String, Object> item : daily) {
            if (today.equals(item.get("date"))) {
                todayActive = (int) item.get("active");
                todayMsgs = (int) item.get("msgs");
                break;
            }
        }
        result.put("todayActive", todayActive);
        result.put("todayMsgs", todayMsgs);

        // ============================================
        // ④ 峰值
        // ============================================
        Map<String, Object> peak = null;
        for (Map<String, Object> item : daily) {
            int a = (int) item.get("active");
            if (peak == null || a > (int) peak.get("active")) {
                peak = item;
            }
        }
        result.put("peak", peak);

        // ============================================
        // ⑤ 用户列表（带最后活跃时间）
        // ============================================
        result.put("userList", buildUserList());

        // ============================================
        // ⑥ 全站心情分布（最近 30 天）
        // ============================================
        result.put("moodDist", buildMoodDist());

        return result;
    }

    /**
     * 组装用户列表
     */
    private List<Map<String, Object>> buildUserList() {
        List<Map<String, Object>> list = new ArrayList<>();

        // 1. 拿到所有用户
        List<Users> users = usersService.list();

        // 2. 拿到每个用户的最后活跃时间
        Map<Long, String> lastActiveMap = new HashMap<>();
        List<Map<String, Object>> lastActiveList = messageMapper.getLastActiveTimes();
        for (Map<String, Object> row : lastActiveList) {
            Object uid = row.get("user_id");
            Object lt = row.get("last_time");
            if (uid != null && lt != null) {
                lastActiveMap.put(((Number) uid).longValue(), String.valueOf(lt));
            }
        }

        // 3. 组装
        for (Users u : users) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", u.getId());
            item.put("username", u.getUsername());
            item.put("nickname", u.getNickname());
            item.put("email", u.getEmail());
            item.put("registerTime", u.getRegisterTime() == null ? "" : u.getRegisterTime().toString().replace("T", " "));
            item.put("lastActive", lastActiveMap.getOrDefault(u.getId(), "—"));
            item.put("deleted", u.getDeleted());
            list.add(item);
        }

        return list;
    }

    /**
     * 组装心情分布
     */
    private Map<String, Integer> buildMoodDist() {
        Map<String, Integer> dist = new HashMap<>();
        List<Map<String, Object>> rows = userMoodMapper.getMoodDist();
        for (Map<String, Object> row : rows) {
            String mood = String.valueOf(row.get("mood"));
            int cnt = ((Number) row.get("cnt")).intValue();
            dist.put(mood, cnt);
        }
        return dist;
    }
}
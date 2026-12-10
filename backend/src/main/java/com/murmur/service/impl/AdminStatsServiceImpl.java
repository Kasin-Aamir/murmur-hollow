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

        long totalUsers = usersService.count();
        result.put("totalUsers", totalUsers);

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

        Map<String, Object> peak = null;
        for (Map<String, Object> item : daily) {
            int a = (int) item.get("active");
            if (peak == null || a > (int) peak.get("active")) {
                peak = item;
            }
        }
        result.put("peak", peak);

        result.put("userList", buildUserList());

        result.put("moodDist", buildMoodDist());

        return result;
    }

    /**
     */
    private List<Map<String, Object>> buildUserList() {
        List<Map<String, Object>> list = new ArrayList<>();

        List<Users> users = usersService.list();

        Map<Long, String> lastActiveMap = new HashMap<>();
        List<Map<String, Object>> lastActiveList = messageMapper.getLastActiveTimes();
        for (Map<String, Object> row : lastActiveList) {
            Object uid = row.get("user_id");
            Object lt = row.get("last_time");
            if (uid != null && lt != null) {
                lastActiveMap.put(((Number) uid).longValue(), String.valueOf(lt));
            }
        }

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
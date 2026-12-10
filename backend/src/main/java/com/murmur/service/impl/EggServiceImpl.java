package com.murmur.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.murmur.chat.ChatHandler;
import com.murmur.entity.EggWords;
import com.murmur.mapper.EggWordsMapper;
import com.murmur.mapper.MessageMapper;
import com.murmur.service.EggService;
import com.murmur.service.UsersService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 */
@Slf4j
@Service
public class EggServiceImpl implements EggService {

    @Autowired
    private EggWordsMapper eggWordsMapper;

    @Autowired
    private MessageMapper messageMapper;

    @Autowired
    private UsersService usersService;

    @Override
    public Map<String, Object> getTodayEgg() {
        Map<String, Object> result = new HashMap<>();
        String today = LocalDate.now().toString();

        EggWords egg = eggWordsMapper.selectOne(new LambdaQueryWrapper<EggWords>()
                .eq(EggWords::getScheduleDate, today)
                .eq(EggWords::getEnabled, 1)
                .last("LIMIT 1"));

        if (egg == null) {
            List<EggWords> pool = eggWordsMapper.selectList(new LambdaQueryWrapper<EggWords>()
                    .isNull(EggWords::getScheduleDate)
                    .eq(EggWords::getEnabled, 1)
                    .orderByAsc(EggWords::getId));

            if (pool.isEmpty()) {
                result.put("content", "");
                return result;
            }

            int hour = LocalTime.now().getHour();
            int slot = hour / 3;
            String seed = today + "#" + slot;
            int index = Math.abs(seed.hashCode()) % pool.size();
            egg = pool.get(index);

            if (egg.getType() != null && !"static".equals(egg.getType())) {
                String tmpContent = replaceVariables(egg.getContent());
                if (shouldFallbackToStatic(egg.getContent(), tmpContent)) {
                    List<EggWords> staticPool = new ArrayList<>();
                    for (EggWords e : pool) {
                        if ("static".equals(e.getType())) {
                            staticPool.add(e);
                        }
                    }
                    if (!staticPool.isEmpty()) {
                        int si = Math.abs(seed.hashCode()) % staticPool.size();
                        egg = staticPool.get(si);
                    }
                }
            }
        }

        String content = egg.getContent();
        content = replaceVariables(content);

        result.put("content", content);
        return result;
    }

    /**
     */
    private boolean shouldFallbackToStatic(String template, String rendered) {
        if (template == null || !template.contains("{")) {
            return false;
        }
        if (rendered.contains("有 1 ") || rendered.contains("有 2 ")
                || rendered.contains("了 1 ") || rendered.contains("了 2 ")
                || rendered.contains("是 1 ") || rendered.contains("是 2 ")) {
            return true;
        }
        return false;
    }

    /**
     */
    private String replaceVariables(String template) {
        if (template == null || !template.contains("{")) {
            return template;
        }

        String result = template;

        if (result.contains("{user}")) {
            long total = usersService.count();
            result = result.replace("{user}", String.valueOf(total));
        }

        if (result.contains("{hour}")) {
            int hour = LocalTime.now().getHour();
            result = result.replace("{hour}", String.valueOf(hour));
        }

        if (result.contains("{night}")) {
            int online = ChatHandler.getOnlineUsers().size();
            result = result.replace("{night}", String.valueOf(online));
        }

        if (result.contains("{active}")) {
            int active = getTodayActive();
            result = result.replace("{active}", String.valueOf(active));
        }

        if (result.contains("{msgs}")) {
            int msgs = getTodayMsgs();
            result = result.replace("{msgs}", String.valueOf(msgs));
        }

        return result;
    }

    private int getTodayActive() {
        return getTodayStat("active");
    }

    private int getTodayMsgs() {
        return getTodayStat("msgs");
    }

    private int getTodayStat(String field) {
        try {
            List<Map<String, Object>> daily = messageMapper.getDailyStats();
            String today = LocalDate.now().toString();
            for (Map<String, Object> row : daily) {
                if (today.equals(String.valueOf(row.get("date")))) {
                    Object v = row.get(field);
                    if (v instanceof Number) {
                        return ((Number) v).intValue();
                    }
                }
            }
        } catch (Exception e) {
            log.warn("查今日统计失败: {}", e.getMessage());
        }
        return 0;
    }
}
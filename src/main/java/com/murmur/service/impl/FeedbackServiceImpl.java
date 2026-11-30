package com.murmur.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.murmur.entity.Feedback;
import com.murmur.entity.Users;
import com.murmur.mapper.FeedbackMapper;
import com.murmur.service.FeedbackService;
import com.murmur.service.UsersService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 反馈服务实现
 */
@Slf4j
@Service
public class FeedbackServiceImpl implements FeedbackService {

    @Autowired
    private FeedbackMapper feedbackMapper;

    @Autowired
    private UsersService usersService;

    @Override
    public boolean submit(Long userId, String content, String contact) {
        if (content == null || content.trim().isEmpty()) {
            return false;
        }
        String c = content.trim();
        if (c.length() > 1000) {
            c = c.substring(0, 1000);
        }

        Feedback fb = new Feedback();
        fb.setUserId(userId);
        fb.setContent(c);
        fb.setContact(contact == null ? null : contact.trim());
        fb.setStatus(0);
        feedbackMapper.insert(fb);

        log.info("收到反馈: userId={}, 长度={}", userId, c.length());
        return true;
    }

    @Override
    public List<Map<String, Object>> listAll() {
        List<Feedback> list = feedbackMapper.selectList(
                new LambdaQueryWrapper<Feedback>().orderByDesc(Feedback::getCreateTime));

        // 查用户信息，拼到每条反馈里
        List<Map<String, Object>> result = new ArrayList<>();
        for (Feedback fb : list) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", fb.getId());
            item.put("userId", fb.getUserId());
            item.put("content", fb.getContent());
            item.put("contact", fb.getContact());
            item.put("status", fb.getStatus());
            item.put("createTime", fb.getCreateTime() == null ? "" : fb.getCreateTime().toString().replace("T", " "));

            // 用户昵称
            Users u = usersService.getById(fb.getUserId());
            if (u != null) {
                item.put("nickname", u.getNickname() != null ? u.getNickname() : u.getUsername());
                item.put("email", u.getEmail());
            } else {
                item.put("nickname", "已注销");
                item.put("email", "");
            }
            result.add(item);
        }
        return result;
    }

    @Override
    public boolean markRead(Long id) {
        Feedback fb = feedbackMapper.selectById(id);
        if (fb == null) {
            return false;
        }
        fb.setStatus(1);
        feedbackMapper.updateById(fb);
        return true;
    }


    @Override
    public List<Map<String, Object>> listByUser(Long userId) {
        List<Feedback> list = feedbackMapper.selectList(
                new LambdaQueryWrapper<Feedback>()
                        .eq(Feedback::getUserId, userId)
                        .orderByDesc(Feedback::getCreateTime));

        List<Map<String, Object>> result = new ArrayList<>();
        for (Feedback fb : list) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", fb.getId());
            item.put("content", fb.getContent());
            item.put("contact", fb.getContact());
            item.put("status", fb.getStatus());
            item.put("createTime", fb.getCreateTime() == null ? "" : fb.getCreateTime().toString().replace("T", " "));
            result.add(item);
        }
        return result;
    }
}
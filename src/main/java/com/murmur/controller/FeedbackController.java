package com.murmur.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.murmur.service.FeedbackService;
import com.murmur.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 反馈
 */
@RestController
public class FeedbackController {

    // 管理员 ID（只有这个用户能看反馈列表）
    private static final long ADMIN_ID = 1L;

    @Autowired
    private FeedbackService feedbackService;

    /**
     * 🚀 提交反馈（普通用户）
     * 请求体：{ "content": "xxx", "contact": "xxx" }
     */
    @RequestMapping("/feedback/submit")
    public Result submit(@RequestBody Map<String, String> req) {
        Long userId = StpUtil.getLoginIdAsLong();
        String content = req.get("content");
        String contact = req.get("contact");

        if (content == null || content.trim().isEmpty()) {
            return Result.error("请填写反馈内容");
        }
        if (content.length() > 1000) {
            return Result.error("反馈内容不能超过 1000 字");
        }

        boolean ok = feedbackService.submit(userId, content, contact);
        if (!ok) {
            return Result.error("提交失败，请稍后再试");
        }
        return Result.success("感谢你的反馈 🌱");
    }

    /**
     * 🚀 反馈列表（仅 admin）
     */
    @RequestMapping("/feedback/list")
    public Result list() {
        Long userId = StpUtil.getLoginIdAsLong();
        if (userId == null || userId != ADMIN_ID) {
            return Result.error("无权访问");
        }

        List<Map<String, Object>> list = feedbackService.listAll();
        return Result.success("查询成功", list);
    }

    /**
     * 🚀 标记已读（仅 admin）
     * 请求体：{ "id": 1 }
     */
    @RequestMapping("/feedback/read")
    public Result markRead(@RequestBody Map<String, Object> req) {
        Long userId = StpUtil.getLoginIdAsLong();
        if (userId == null || userId != ADMIN_ID) {
            return Result.error("无权访问");
        }

        Object idObj = req.get("id");
        if (idObj == null) {
            return Result.error("缺少 id");
        }
        Long id = Long.valueOf(idObj.toString());

        boolean ok = feedbackService.markRead(id);
        if (!ok) {
            return Result.error("标记失败");
        }
        return Result.success("已标记为已读");
    }


    /**
     * 🚀 我的反馈（普通用户查自己的）
     */
    @RequestMapping("/feedback/my")
    public Result myFeedback() {
        Long userId = StpUtil.getLoginIdAsLong();
        List<Map<String, Object>> list = feedbackService.listByUser(userId);
        return Result.success("查询成功", list);
    }
}
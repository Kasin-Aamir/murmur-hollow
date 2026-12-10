package com.murmur.chat;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.murmur.entity.Message;
import com.murmur.ai.AiService;
import com.murmur.service.MessageService;
import com.murmur.util.Result;
import com.murmur.vo.ChatHistoryBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@RestController
public class ChatController {

    @Autowired
    private MessageService messageService;

    @RequestMapping("/onlineUsers")
    public Result getOnlineUsers() {
        Set<String> onlineIds = ChatHandler.getOnlineUsers();

        List<String> resultList = new ArrayList<>(onlineIds);

        return Result.success("查询成功", resultList);
    }

    @RequestMapping("/message/history")
    public Result getHistory(@RequestBody ChatHistoryBean historyBean) {

        // 强制用当前登录用户的ID，忽略前端传的 fromUserId
        Long fromUserId = StpUtil.getLoginIdAsLong();

        Long toUserId = historyBean.getToUserId();

        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w.eq(Message::getFromUserId, fromUserId).eq(Message::getToUserId, toUserId))
                .or(w -> w.eq(Message::getFromUserId, toUserId).eq(Message::getToUserId, fromUserId));
        wrapper.orderByAsc(Message::getCreateTime).last("LIMIT 100");

        List<Message> messages = messageService.list(wrapper);
        return Result.success("查询成功", messages);
    }

}

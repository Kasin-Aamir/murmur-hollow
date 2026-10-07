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
@CrossOrigin
public class ChatController {

    @Autowired
    private MessageService messageService;

    // 👇 新增的接口：获取在线用户ID列表
    @RequestMapping("/onlineUsers")
    public Result getOnlineUsers() {
        // 调用刚才在 ChatHandler 里写的方法，拿到Set集合
        Set<String> onlineIds = ChatHandler.getOnlineUsers();

        // 转成 List 方便返回给前端
        List<String> resultList = new ArrayList<>(onlineIds);

        // 用你项目里现成的 Result 类包装一下返回
        return Result.success("查询成功", resultList);
    }

    // 🚀 改成 POST 请求，用 @RequestBody 接收 JSON
    @RequestMapping("/message/history")
    public Result getHistory(@RequestBody ChatHistoryBean historyBean) {

//        Long fromUserId = historyBean.getFromUserId();
        // 🚀 强制用当前登录用户的ID，忽略前端传的 fromUserId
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

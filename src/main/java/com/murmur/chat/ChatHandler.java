package com.murmur.chat;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.murmur.ai.AiService;
import com.murmur.entity.Message;
import com.murmur.mapper.MessageMapper;
import com.murmur.service.MessageService;
import com.murmur.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ChatHandler extends TextWebSocketHandler {

    @Autowired
    private MessageService messageService;
    @Autowired
    private AiService aiService;

    // 存所有在线用户，key是用户ID，value是连接
    private static final Map<String, WebSocketSession> users = new ConcurrentHashMap<>();

    // 👇 加上这段代码！这就是暴露给别人调用的“小窗户”！
    public static Set<String> getOnlineUsers() {
        // users.keySet() 就是拿出在线用户的ID（比如 ["100", "101"]）
        return users.keySet();
    }

    // 👇 新增：一个专门用来广播“谁上线/下线”的方法
    private void broadcastStatus(String userId, boolean isOnline) {
        // 拼一个特殊的消息格式（前端靠这个前缀来识别）
        String message = "__STATUS__:" + userId + ":" + isOnline;
        TextMessage textMessage = new TextMessage(message);

        // 遍历所有人，把这个消息推给他们
        for (WebSocketSession session : users.values()) {
            if (session.isOpen()) {
                try {
                    session.sendMessage(textMessage);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }


    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String query = session.getUri().getQuery(); // 获取 URL 参数
        if (query != null && query.contains("userId=")) {
            String userId = query.split("=")[1];
            session.getAttributes().put("userId", userId);
            users.put(userId, session);
            System.out.println(userId + " 上线了，当前在线：" + users.keySet());

            broadcastStatus(userId, true);   // 谁上线
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload(); // 格式：接收者ID|内容
        String[] parts = payload.split("\\|", 2);

        if (parts.length == 2) {
            String toUser = parts[0];   // 收件人ID
            String content = parts[1];  // 消息内容
            String fromUser = (String) session.getAttributes().get("userId"); // 发件人ID

            // 🚀 1. AI 拦截：如果收件人是 AI（用 -1 判断）
            // 🚀 AI 拦截：如果收件人是 AI
            if ("-1".equals(toUser)) {
                // 1. 先把用户发给 AI 的消息存库
                saveMessage(fromUser, "-1", content);

                // 2. 查最近 10 条历史消息（你和 AI 之间的）
                LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
                wrapper.and(w -> w.eq(Message::getFromUserId, Long.valueOf(fromUser))
                                .eq(Message::getToUserId, -1L))
                        .or(w -> w.eq(Message::getFromUserId, -1L)
                                .eq(Message::getToUserId, Long.valueOf(fromUser)));
                wrapper.orderByDesc(Message::getCreateTime).last("LIMIT 10");
                List<Message> history = messageService.list(wrapper);

                // 3. 把历史记录反转成时间正序（从老到新），并转换成 AI API 需要的格式
                Collections.reverse(history);
                List<Map<String, String>> historyMessages = new ArrayList<>();
                for (Message msg : history) {
                    Map<String, String> map = new HashMap<>();
                    // 如果发件人是 -1，说明是 AI 回复的
                    if (msg.getFromUserId() == -1L) {
                        map.put("role", "assistant");
                    } else {
                        map.put("role", "user");
                    }
                    map.put("content", msg.getContent());
                    historyMessages.add(map);
                }

                // 4. 调 AI 拿回复
                String aiReply = aiService.chat(historyMessages);

                // 5. 把 AI 的回复也存库
                saveMessage("-1", fromUser, aiReply);

                // 6. 推送给用户
                session.sendMessage(new TextMessage("-1：" + aiReply));
                return;
            }

            // 🚀 2. 真人聊天：先存库，再转发
            saveMessage(fromUser, toUser, content);

            WebSocketSession target = users.get(toUser);
            if (target != null && target.isOpen()) {
                target.sendMessage(new TextMessage(fromUser + "：" + content));
            } else {
                session.sendMessage(new TextMessage("对方不在线"));
            }
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        String userId = (String) session.getAttributes().get("userId");
        if (userId != null) {
            users.remove(userId);
            System.out.println(userId + " 下线了");

            broadcastStatus(userId, false);  // 谁下线
        }
    }

    /**
     * 将消息持久化到数据库（私有辅助方法）
     */
    private void saveMessage(String fromUser, String toUser, String content) {
        try {
            Message msg = new Message();
            // 把字符串 ID 转成 Long 存入数据库
            msg.setFromUserId(Long.valueOf(fromUser));
            msg.setToUserId(Long.valueOf(toUser));
            msg.setContent(content);

            // 调用 Service 层保存（注意：要确保类头部已经 @Autowired 了 MessageService）
            messageService.save(msg);
            System.out.println("消息已持久化到 MySQL！");
        } catch (Exception e) {
            System.err.println("存库失败：" + e.getMessage());
        }
    }
}
package com.murmur.chat;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.murmur.ai.AiService;
import com.murmur.entity.Message;
import com.murmur.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.*;

@Component
public class ChatHandler extends TextWebSocketHandler {

    @Autowired
    private MessageService messageService;
    @Autowired
    private AiService aiService;

    // 🚀 主动问候调度器
    private static final ScheduledExecutorService proactiveScheduler =
            Executors.newScheduledThreadPool(2);
    private static final Map<String, ScheduledFuture<?>> proactiveTasks = new ConcurrentHashMap<>();

    // 🚀 记录每个用户最后一次发消息的时间戳，用于防刷
    private static final Map<String, Long> lastMsgTime = new ConcurrentHashMap<>();

    // 存所有在线用户，key是用户ID，value是连接
    private static final Map<String, WebSocketSession> users = new ConcurrentHashMap<>();

    // 🚀 返回在线用户名单的副本，防止外部修改
    public static Set<String> getOnlineUsers() {
        return new HashSet<>(users.keySet());
    }

    // 👇 新增：一个专门用来广播“谁上线/下线”的方法
    private void broadcastStatus(String userId, boolean isOnline) {
        String message = "__STATUS__:" + userId + ":" + isOnline;
        TextMessage textMessage = new TextMessage(message);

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
        String query = session.getUri().getQuery();

        if (query != null && query.contains("token=")) {
            try {
                String token = query.substring(query.indexOf("token=") + 6);
                if (token.contains("&")) {
                    token = token.substring(0, token.indexOf("&"));
                }

                Object loginId = StpUtil.getLoginIdByToken(token);
                if (loginId == null) {
                    session.close();
                    return;
                }

                String userId = loginId.toString();
                session.getAttributes().put("userId", userId);
                users.put(userId, session);
                System.out.println(userId + " 上线了");
                broadcastStatus(userId, true);

            } catch (Exception e) {
                System.err.println("解析 token 失败：" + e.getMessage());
                session.close();
            }
        } else {
            session.close();
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload(); // 格式：接收者ID|内容
        String[] parts = payload.split("\\|", 2);

        if (parts.length == 2) {
            String toUser = parts[0];   // 收件人ID
            String content = parts[1];  // 消息内容

            // 🚀 输入长度限制：超过 500 字直接拒绝
            if (content.length() > 500) {
                session.sendMessage(new TextMessage("消息太长啦，简短一点聊～"));
                return;
            }

            String fromUser = (String) session.getAttributes().get("userId"); // 发件人ID

            // 🚀 防刷限流：同一个用户 1 秒内只能发一条
            long now = System.currentTimeMillis();
            Long last = lastMsgTime.get(fromUser);
            if (last != null && now - last < 1000) {
                session.sendMessage(new TextMessage("慢一点，喘口气～"));
                return;
            }
            lastMsgTime.put(fromUser, now);

            // ==========================================
            // 🚀 1. AI 拦截：如果收件人是 AI
            // ==========================================
            if ("-1".equals(toUser)) {
                // 1.1 先把用户发给 AI 的消息存库
                saveMessage(fromUser, "-1", content);

                // 1.2 查最近 10 条历史消息
                LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
                wrapper.and(w -> w.eq(Message::getFromUserId, Long.valueOf(fromUser))
                                .eq(Message::getToUserId, -1L))
                        .or(w -> w.eq(Message::getFromUserId, -1L)
                                .eq(Message::getToUserId, Long.valueOf(fromUser)));
                wrapper.orderByDesc(Message::getCreateTime).last("LIMIT 10");
                List<Message> history = messageService.list(wrapper);

                // 1.3 转成 AI API 需要的格式
                Collections.reverse(history);
                List<Map<String, String>> historyMessages = new ArrayList<>();
                for (Message msg : history) {
                    Map<String, String> map = new HashMap<>();
                    map.put("role", msg.getFromUserId() == -1L ? "assistant" : "user");
                    map.put("content", msg.getContent());
                    historyMessages.add(map);
                }

                // 1.4 调 AI 拿回复
                String aiReply = aiService.chat(historyMessages);

                // 1.5 把 AI 的回复也存库
                saveMessage("-1", fromUser, aiReply);

                // 1.6 推送给用户
                session.sendMessage(new TextMessage("-1：" + aiReply));

                // 🚀 1.7 用户发消息，重置主动问候计时
                resetProactiveTimer(fromUser);
                return;
            }

            // ==========================================
            // 🚀 2. 真人聊天：先存库，再转发
            // ==========================================
            saveMessage(fromUser, toUser, content);

            WebSocketSession target = users.get(toUser);
            if (target != null && target.isOpen()) {
                target.sendMessage(new TextMessage(fromUser + "：" + content));
            } else {
                session.sendMessage(new TextMessage("对方不在线"));
            }

//            // 🚀 用户发消息给真人，也重置主动问候计时（用户在场就不打扰）
//            resetProactiveTimer(fromUser);
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        String userId = (String) session.getAttributes().get("userId");
        if (userId != null) {
            users.remove(userId);
            lastMsgTime.remove(userId);
            System.out.println(userId + " 下线了");

            // 🚀 清理主动问候定时器，防止给已下线的人发消息扣 Token
            ScheduledFuture<?> task = proactiveTasks.remove(userId);
            if (task != null) {
                task.cancel(false);
            }

            broadcastStatus(userId, false);
        }
    }

    /**
     * 将消息持久化到数据库
     */
    private void saveMessage(String fromUser, String toUser, String content) {
        try {
            Message msg = new Message();
            msg.setFromUserId(Long.valueOf(fromUser));
            msg.setToUserId(Long.valueOf(toUser));
            msg.setContent(content);
            messageService.save(msg);
            System.out.println("消息已持久化到 MySQL！");
        } catch (Exception e) {
            System.err.println("存库失败：" + e.getMessage());
        }
    }

    /**
     * 用户发消息 → 重置 3 分钟倒计时
     */
    private void resetProactiveTimer(String userId) {
        ScheduledFuture<?> old = proactiveTasks.get(userId);
        if (old != null) {
            old.cancel(false);
        }
        scheduleProactive(userId, 3, 1);
    }

    /**
     * 安排主动问候（round=1: 3分钟后；round=2: 再5分钟后）
     */
    private void scheduleProactive(String userId, int minutes, int round) {
        ScheduledFuture<?> task = proactiveScheduler.schedule(() -> {
            try {
                // 🚀 发送前检查会话是否还在
                WebSocketSession s = users.get(userId);
                if (s == null || !s.isOpen()) {
                    proactiveTasks.remove(userId);
                    return; // 用户已离线，静默退出，不发不扣费
                }

                // 🚀 查最近 5 条和 AI 的聊天记录，作为上下文
                LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
                wrapper.and(w -> w.eq(Message::getFromUserId, Long.valueOf(userId))
                                .eq(Message::getToUserId, -1L))
                        .or(w -> w.eq(Message::getFromUserId, -1L)
                                .eq(Message::getToUserId, Long.valueOf(userId)));
                wrapper.orderByDesc(Message::getCreateTime).last("LIMIT 5");
                List<Message> history = messageService.list(wrapper);
                Collections.reverse(history);

                // 转成 AI 需要的格式
                List<Map<String, String>> historyMessages = new ArrayList<>();
                for (Message m : history) {
                    Map<String, String> map = new HashMap<>();
                    map.put("role", m.getFromUserId() == -1L ? "assistant" : "user");
                    map.put("content", m.getContent());
                    historyMessages.add(map);
                }

                // 🚀 调 AI 生成主动问候
                String greeting = aiService.proactiveGreeting(historyMessages);
                if (greeting == null || greeting.trim().isEmpty()) {
                    proactiveTasks.remove(userId);
                    return;
                }

                // 存库（历史记录完整）
                saveMessage("-1", userId, greeting);

                // 推送
                s.sendMessage(new TextMessage("-1：" + greeting));

                // 第一轮 → 继续第二轮；第二轮 → 结束
                if (round == 1) {
                    scheduleProactive(userId, 5, 2);
                } else {
                    proactiveTasks.remove(userId);
                }
            } catch (Exception e) {
                System.err.println("主动问候失败：" + e.getMessage());
                proactiveTasks.remove(userId);
            }
        }, minutes, TimeUnit.MINUTES);

        proactiveTasks.put(userId, task);
    }
}
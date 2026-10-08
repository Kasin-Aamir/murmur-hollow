package com.murmur.chat;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.murmur.ai.AiService;
import com.murmur.entity.Message;
import com.murmur.service.MessageService;
import com.murmur.util.SensitiveWordUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.*;

@Slf4j
@Component
public class ChatHandler extends TextWebSocketHandler {

    @Autowired
    private MessageService messageService;
    @Autowired
    private AiService aiService;

    // 🚀 消息分片调度器，专门负责延迟推送多段消息
    private static final ScheduledExecutorService chunkScheduler =
            Executors.newScheduledThreadPool(4);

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

    // 👇 一个专门用来广播"谁上线/下线"的方法
    private void broadcastStatus(String userId, boolean isOnline) {
        String message = "__STATUS__:" + userId + ":" + isOnline;
        TextMessage textMessage = new TextMessage(message);

        for (WebSocketSession session : users.values()) {
            if (session.isOpen()) {
                try {
                    session.sendMessage(textMessage);
                } catch (IOException e) {
                    // 🚀 广播失败不致命，打 warn 就够
                    log.warn("广播在线状态失败: {}", e.getClass().getSimpleName());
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
                log.info("用户上线: userId={}", userId);
                broadcastStatus(userId, true);

            } catch (Exception e) {
                // 🚀 只打异常类型，不打 message（可能带 token）
                log.warn("解析 token 失败: {}", e.getClass().getSimpleName());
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

            // 🚀 敏感词过滤
            if (SensitiveWordUtil.contains(content)) {
                session.sendMessage(new TextMessage("消息里有敏感词，换个说法吧～"));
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

                // 🚀 1.5 按 ||| 拆分 AI 回复，分条延迟推送
                String[] chunks = aiReply.split("\\|\\|\\|");
                for (int i = 0; i < chunks.length; i++) {
                    final String chunk = chunks[i].trim();
                    if (chunk.isEmpty()) {
                        continue;
                    }

                    final int delay = i * 800; // 每条间隔 800ms，像真人打字

                    chunkScheduler.schedule(() -> {
                        try {
                            WebSocketSession s = users.get(fromUser);
                            if (s != null && s.isOpen()) {
                                s.sendMessage(new TextMessage("-1：" + chunk));
                            }
                        } catch (Exception e) {
                            log.warn("推送 AI 分片失败: {}", e.getClass().getSimpleName());
                        }
                    }, delay, TimeUnit.MILLISECONDS);

                    // 每条独立存库，刷新后也是分条显示
                    saveMessage("-1", fromUser, chunk);
                }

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
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        String userId = (String) session.getAttributes().get("userId");
        if (userId != null) {
            users.remove(userId);
            lastMsgTime.remove(userId);
            log.info("用户下线: userId={}", userId);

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
            // 🚀 成功不打日志（避免日志爆炸，也保护隐私）
        } catch (Exception e) {
            // 🚀 数据库异常打完整堆栈，方便排查（不含敏感数据）
            log.error("消息存库失败: fromUser={}, toUser={}", fromUser, toUser, e);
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
        // 🚀 第一轮：3-5 分钟随机（180~300 秒）
//        180 + new Random().nextInt(121); // 3-5 分钟
        int randomSeconds = 90;
        scheduleProactive(userId, randomSeconds, 1);
    }

    /**
     * 安排主动问候（round=1: 3分钟后；round=2: 再5分钟后）
     */
    private void scheduleProactive(String userId, int seconds, int round) {
        ScheduledFuture<?> task = proactiveScheduler.schedule(() -> {
            try {
                // 🚀 检查用户当前是否在线
                WebSocketSession s = users.get(userId);
                boolean isOnline = (s != null && s.isOpen());

                // 🚀 第二轮：用户还离线 → 直接停，不再堆积
                if (round == 2 && !isOnline) {
                    proactiveTasks.remove(userId);
                    log.info("主动问候第二轮取消: userId={} 仍离线", userId);
                    return;
                }

                // 🚀 用户刚刚发过消息（10秒内）→ 跳过这次问候
                Long last = lastMsgTime.get(userId);
                if (isOnline && last != null && System.currentTimeMillis() - last < 10000) {
                    proactiveTasks.remove(userId);
                    return;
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

                List<Map<String, String>> historyMessages = new ArrayList<>();
                for (Message m : history) {
                    Map<String, String> map = new HashMap<>();
                    map.put("role", m.getFromUserId() == -1L ? "assistant" : "user");
                    map.put("content", m.getContent());
                    historyMessages.add(map);
                }

                // 🚀 调 AI 生成问候
                String greeting = aiService.proactiveGreeting(historyMessages, round);
                if (greeting == null || greeting.trim().isEmpty()) {
                    proactiveTasks.remove(userId);
                    return;
                }

                // 🚀 按 ||| 拆分，逐条存库 + 推送
                String[] chunks = greeting.split("\\|\\|\\|");
                for (int i = 0; i < chunks.length; i++) {
                    final String chunk = chunks[i].trim();
                    if (chunk.isEmpty()) {
                        continue;
                    }

                    // 存库：不管在不在线，都存（下次上线能看到）
                    saveMessage("-1", userId, chunk);

                    // 推送：只有在线才推
                    if (isOnline) {
                        final int delay = i * 800;
                        chunkScheduler.schedule(() -> {
                            try {
                                WebSocketSession ss = users.get(userId);
                                if (ss != null && ss.isOpen()) {
                                    ss.sendMessage(new TextMessage("-1：" + chunk));
                                }
                            } catch (Exception e) {
                                log.warn("推送主动问候失败: {}", e.getClass().getSimpleName());
                            }
                        }, delay, TimeUnit.MILLISECONDS);
                    }
                }

                // 🚀 只发一次，不再安排第二轮
                proactiveTasks.remove(userId);

            } catch (Exception e) {
                log.warn("主动问候失败: {}", e.getClass().getSimpleName());
                proactiveTasks.remove(userId);
            }
        }, seconds, TimeUnit.SECONDS);

        proactiveTasks.put(userId, task);
    }
}
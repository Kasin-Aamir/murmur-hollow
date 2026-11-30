package com.murmur.chat;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.murmur.ai.AiService;
import com.murmur.entity.Message;
import com.murmur.service.MemoryService;
import com.murmur.service.MessageService;
import com.murmur.util.RedisLimitUtil;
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

    @Autowired
    private RedisLimitUtil redisLimitUtil;

    @Autowired
    private MemoryService memoryService;

    // 🚀 每日 AI 对话上限
    private static final int DAILY_USER_LIMIT = 20;

    // 🚀 同一用户 2 秒内只能发一条
    private static final long MIN_INTERVAL_MS = 2000;

    // 🚀 debounce 窗口：800ms 内的消息合并成一次 AI 调用
    private static final long AI_DEBOUNCE_MS = 800;

    // 🚀 主动问候延迟范围（180~300 秒 = 3-5 分钟）
    private static final int PROACTIVE_MIN_SECONDS = 180;
    private static final int PROACTIVE_RANDOM_RANGE = 121; // 180 + [0, 120] = [180, 300]




    // 🚀 AI 调用线程池（异步，不阻塞 handleTextMessage）
    private static final ExecutorService aiExecutor = Executors.newFixedThreadPool(4);

    // 🚀 新增：记忆提取专用线程池（避免和 AI 对话抢线程）
    private static final ExecutorService memoryExecutor = Executors.newFixedThreadPool(2);

    // 🚀 分片推送调度器
    private static final ScheduledExecutorService chunkScheduler = Executors.newScheduledThreadPool(4);

    // 🚀 debounce 调度器
    private static final ScheduledExecutorService debounceScheduler = Executors.newScheduledThreadPool(4);

    // 🚀 主动问候调度器
    private static final ScheduledExecutorService proactiveScheduler = Executors.newScheduledThreadPool(2);

    // 🚀 每个用户的 AI 对话状态
    private static final Map<String, UserAiState> userAiStates = new ConcurrentHashMap<>();

    // 🚀 主动问候任务
    private static final Map<String, ScheduledFuture<?>> proactiveTasks = new ConcurrentHashMap<>();

    // 🚀 用户最后发消息时间
    private static final Map<String, Long> lastMsgTime = new ConcurrentHashMap<>();

    // 🚀 在线用户
    private static final Map<String, WebSocketSession> users = new ConcurrentHashMap<>();

    // 🚀 随机数生成器（复用，避免每次 new）
    private static final Random RANDOM = new Random();

    /**
     * 🚀 每个用户的 AI 对话状态
     */
    private static class UserAiState {
        volatile long version = 0;
        volatile ScheduledFuture<?> debounceTask = null;
    }

    public static Set<String> getOnlineUsers() {
        return new HashSet<>(users.keySet());
    }

    private void broadcastStatus(String userId, boolean isOnline) {
        String message = "__STATUS__:" + userId + ":" + isOnline;
        TextMessage textMessage = new TextMessage(message);
        for (WebSocketSession session : users.values()) {
            if (session.isOpen()) {
                try {
                    session.sendMessage(textMessage);
                } catch (IOException e) {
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
                log.warn("解析 token 失败: {}", e.getClass().getSimpleName());
                session.close();
            }
        } else {
            session.close();
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload();
        String[] parts = payload.split("\\|", 2);

        if (parts.length == 2) {
            String toUser = parts[0];
            String content = parts[1];

            // 🚀 防护 1：长度限制
            if (content.length() > 500) {
                session.sendMessage(new TextMessage("消息太长啦，简短一点聊～"));
                return;
            }

            // 🚀 防护 2：敏感词
            if (SensitiveWordUtil.contains(content)) {
                session.sendMessage(new TextMessage("消息里有敏感词，换个说法吧～"));
                return;
            }

            String fromUser = (String) session.getAttributes().get("userId");

            // ==========================================
            // 🚀 分支 1：AI 对话
            // ==========================================
            if ("-1".equals(toUser)) {
                handleAiMessage(fromUser, content);
                return;
            }

            // ==========================================
            // 🚀 分支 2：真人聊天（1 秒限流）
            // ==========================================
            long now = System.currentTimeMillis();
            Long last = lastMsgTime.get(fromUser);
            if (last != null && now - last < 1000) {
                session.sendMessage(new TextMessage("慢一点，喘口气～"));
                return;
            }
            lastMsgTime.put(fromUser, now);

            saveMessage(fromUser, toUser, content);
            WebSocketSession target = users.get(toUser);
            if (target != null && target.isOpen()) {
                target.sendMessage(new TextMessage(fromUser + "：" + content));
            } else {
                session.sendMessage(new TextMessage("对方不在线"));
            }

            // 🚀 修复：用户发消息给真人，也重置主动问候计时
            // 原因：用户正在跟好友聊天，AI 突然插一句"你还好吗"很怪
//            resetProactiveTimer(fromUser);
        }
    }

    /**
     * 🚀 处理 AI 消息（三时机核心）
     */
    private void handleAiMessage(String fromUser, String content) throws Exception {
        Long uid = Long.valueOf(fromUser);
        long now = System.currentTimeMillis();

        // 🚀 防护 3：2 秒限流
        Long last = lastMsgTime.get(fromUser);
        if (last != null && now - last < MIN_INTERVAL_MS) {
            WebSocketSession s = users.get(fromUser);
            if (s != null && s.isOpen()) {
                s.sendMessage(new TextMessage("慢一点，喘口气～"));
            }
            return;
        }

        // 🚀 防护 4：每日上限（先查，不 +1）
        long used = redisLimitUtil.getUserChat(uid);
        if (used >= DAILY_USER_LIMIT) {
            WebSocketSession s = users.get(fromUser);
            if (s != null && s.isOpen()) {
                s.sendMessage(new TextMessage("今天的倾诉次数用完啦，小树会在这里等你明天再来～"));
            }
            return;
        }

        // 🚀 先存库（失败就终止，不给用户白扣次数）
        if (!saveMessage(fromUser, "-1", content)) {
            WebSocketSession s = users.get(fromUser);
            if (s != null && s.isOpen()) {
                s.sendMessage(new TextMessage("刚才没发送成功，再试一次好吗～"));
            }
            return;
        }

        // 🚀 存库成功，更新计数
        lastMsgTime.put(fromUser, now);
        redisLimitUtil.incrUserChat(uid);

        // 🚀 异步提取并保存记忆（防止阻塞主聊天流程）
        final Long finalUid = uid;
        final String finalContent = content;
        memoryExecutor.submit(() -> {
            try {
                memoryService.extractAndSave(finalUid, finalContent);
            } catch (Exception e) {
                log.warn("提取记忆任务失败: {}", e.getMessage());
            }
        });

        // ==========================================
        // 🚀 时机 1 + 时机 2：debounce + 版本号
        // ==========================================
        UserAiState state = userAiStates.computeIfAbsent(fromUser, k -> new UserAiState());

        // 🚀 版本 +1（让在跑的旧 AI 任务失效）
        final long myVersion = ++state.version;

        // 🚀 取消旧的 debounce（合并）
        ScheduledFuture<?> oldDebounce = state.debounceTask;
        if (oldDebounce != null) {
            oldDebounce.cancel(false);
        }

        // 🚀 启动新的 debounce：800ms 内不再来消息，才真正调 AI
        state.debounceTask = debounceScheduler.schedule(() -> {
            if (state.version != myVersion) {
                return;
            }
            aiExecutor.submit(() -> executeAiCall(fromUser, myVersion, state));
        }, AI_DEBOUNCE_MS, TimeUnit.MILLISECONDS);
    }

    /**
     * 🚀 真正执行 AI 调用 + 分片推送
     */
    private void executeAiCall(String fromUser, long myVersion, UserAiState state) {
        try {
            // 🚀 查最近 10 条历史
            LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
            wrapper.and(w -> w.eq(Message::getFromUserId, Long.valueOf(fromUser))
                            .eq(Message::getToUserId, -1L))
                    .or(w -> w.eq(Message::getFromUserId, -1L)
                            .eq(Message::getToUserId, Long.valueOf(fromUser)));
            wrapper.orderByDesc(Message::getCreateTime).last("LIMIT 50");
            List<Message> history = messageService.list(wrapper);

            Collections.reverse(history);
            List<Map<String, String>> historyMessages = new ArrayList<>();
            for (Message msg : history) {
                Map<String, String> map = new HashMap<>();
                map.put("role", msg.getFromUserId() == -1L ? "assistant" : "user");
                map.put("content", msg.getContent());
                historyMessages.add(map);
            }

            // 🚀 时机 2 检查点 1：AI 调用前
            if (state.version != myVersion) {
                log.info("AI 任务取消（调用前）: userId={}", fromUser);
                return;
            }

            // 🚀 调 AI
            String aiReply = aiService.chat(historyMessages, Long.valueOf(fromUser));

            // 🚀 时机 2 检查点 2：AI 调用后
            if (state.version != myVersion) {
                log.info("AI 任务取消（调用后）: userId={}", fromUser);
                return;
            }

            // ==========================================
            // 🚀 时机 3：开始分片推送
            // 从这一刻起，不再检查版本 —— 老分片推完
            // ==========================================
            String[] chunks = aiReply.split("\\|\\|\\|");
            for (int i = 0; i < chunks.length; i++) {
                final String chunk = chunks[i].trim();
                if (chunk.isEmpty()) {
                    continue;
                }
                final int delay = i * 800;
                chunkScheduler.schedule(() -> {
                    try {
                        WebSocketSession s = users.get(fromUser);
                        if (s != null && s.isOpen()) {
                            s.sendMessage(new TextMessage("-1：" + chunk));
                        }
                        saveMessage("-1", fromUser, chunk);
                    } catch (Exception e) {
                        log.warn("推送 AI 分片失败: {}", e.getClass().getSimpleName());
                    }
                }, delay, TimeUnit.MILLISECONDS);
            }

            resetProactiveTimer(fromUser);

        } catch (Exception e) {
            log.error("AI 任务异常: userId={}", fromUser, e);
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        String userId = (String) session.getAttributes().get("userId");
        if (userId != null) {
            users.remove(userId);
            lastMsgTime.remove(userId);

            UserAiState state = userAiStates.remove(userId);
            if (state != null && state.debounceTask != null) {
                state.debounceTask.cancel(false);
            }

            log.info("用户下线: userId={}", userId);

            // 🚀 用户下线，取消主动问候任务（不区分是不是自己，直接删这行）
            ScheduledFuture<?> task = proactiveTasks.remove(userId);
            if (task != null) {
                task.cancel(false);
            }
            broadcastStatus(userId, false);
        }
    }

    /**
     * 存消息，返回是否成功
     */
    private boolean saveMessage(String fromUser, String toUser, String content) {
        try {
            Message msg = new Message();
            msg.setFromUserId(Long.valueOf(fromUser));
            msg.setToUserId(Long.valueOf(toUser));
            msg.setContent(content);
            messageService.save(msg);
            return true;
        } catch (Exception e) {
            log.error("消息存库失败: fromUser={}, toUser={}", fromUser, toUser, e);
            return false;
        }
    }

    /**
     * 🚀 重置主动问候计时器
     * 用户发消息后调用：取消旧的定时器，安排新的
     */
    private void resetProactiveTimer(String userId) {
        // 🚀 取消旧的（如果有）
        ScheduledFuture<?> old = proactiveTasks.get(userId);
        if (old != null) {
            old.cancel(false);
        }

        // 🚀 修复：从固定 90 秒改成 3-5 分钟随机
        int randomSeconds = PROACTIVE_MIN_SECONDS + RANDOM.nextInt(PROACTIVE_RANDOM_RANGE);

        scheduleProactive(userId, randomSeconds);
    }

    /**
     * 🚀 安排主动问候
     * <p>
     * 修复点：用 selfHolder 让任务能拿到自己的引用
     * 最后 remove(userId, selfHolder[0]) 只有"排班表里还是我"才删
     * 避免误删新任务（竞态修复）
     */
    private void scheduleProactive(String userId, int seconds) {
        // 🚀 单元素数组，用来装"我自己"
        final ScheduledFuture<?>[] selfHolder = new ScheduledFuture<?>[1];

        ScheduledFuture<?> task = proactiveScheduler.schedule(() -> {
            try {
                // 🚀 检查在线
                WebSocketSession s = users.get(userId);
                boolean isOnline = (s != null && s.isOpen());

                // 🚀 用户刚刚发过消息（10 秒内）→ 跳过这次问候
                Long last = lastMsgTime.get(userId);
                if (isOnline && last != null && System.currentTimeMillis() - last < 10000) {
                    return;
                }

                // 🚀 查最近 5 条对话作为上下文
                LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
                wrapper.and(w -> w.eq(Message::getFromUserId, Long.valueOf(userId))
                                .eq(Message::getToUserId, -1L))
                        .or(w -> w.eq(Message::getFromUserId, -1L)
                                .eq(Message::getToUserId, Long.valueOf(userId)));
                wrapper.orderByDesc(Message::getCreateTime).last("LIMIT 50");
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
                String greeting = aiService.proactiveGreeting(historyMessages, 1, Long.valueOf(userId));
                if (greeting == null || greeting.trim().isEmpty()) {
                    return;
                }

                // 🚀 分片推送（不管在不在线都存库，下次上线能看到）
                String[] chunks = greeting.split("\\|\\|\\|");
                for (int i = 0; i < chunks.length; i++) {
                    final String chunk = chunks[i].trim();
                    if (chunk.isEmpty()) {
                        continue;
                    }
                    saveMessage("-1", userId, chunk);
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
            } catch (Exception e) {
                log.warn("主动问候失败: {}", e.getClass().getSimpleName());
            } finally {
                // ==========================================
                // 🚀 竞态修复核心：
                // 只有排班表里还是"我"，才删
                // 如果用户中途发了新消息，排班表里已经换成新任务了
                // 那这里 remove 会失败（值不匹配），不会误删新任务
                // ==========================================
                proactiveTasks.remove(userId, selfHolder[0]);
            }
        }, seconds, TimeUnit.SECONDS);

        // 🚀 关键：任务创建后，把"自己"塞进 holder，任务体里就能拿到
        selfHolder[0] = task;

        // 🚀 放进排班表
        proactiveTasks.put(userId, task);
    }
}


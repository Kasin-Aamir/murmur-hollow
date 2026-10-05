package com.murmur.chat;

import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class ChatHandler extends TextWebSocketHandler {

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

            broadcastStatus(userId, true);
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload(); // 格式：B|你好
        String[] parts = payload.split("\\|", 2);
        if (parts.length == 2) {
            String toUser = parts[0]; // 发给谁
            String content = parts[1]; // 内容
            String fromUser = (String) session.getAttributes().get("userId"); // 谁发的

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
            broadcastStatus(userId, false);
        }
    }
}
package com.murmur.chat;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;


@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    // 🚀 改成注入，而不是 new
    @Autowired
    private ChatHandler chatHandler;

    // 注册 WebSocket 处理器。
    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        // 允许跨域，前端连这个地址 ws://localhost:8080/chat?userId=A
        registry.addHandler(chatHandler, "/chat")
                .setAllowedOriginPatterns("*");   // 🚀 * → allowedOriginPatterns
    }
}
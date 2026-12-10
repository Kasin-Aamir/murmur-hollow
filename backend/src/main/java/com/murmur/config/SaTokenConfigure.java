package com.murmur.config;

import cn.dev33.satoken.context.SaHolder;
import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class SaTokenConfigure implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new SaInterceptor(handle -> {
                    if ("OPTIONS".equalsIgnoreCase(SaHolder.getRequest().getMethod())) {
                        return;
                    }

                    String path = SaHolder.getRequest().getRequestPath();

                    if ("/login".equals(path) || "/register".equals(path)
                            || "/error".equals(path) || "/mail/test".equals(path)
                            || "/auth/email/send".equals(path) || "/auth/email/login".equals(path)
                            || "/rag/status".equals(path)) {
                        return;
                    }

                    if (path.startsWith("/chat")) {
                        return;
                    }

                    if (path.matches(".*\\.(js|css|png|jpg|jpeg|gif|svg|ico|woff|woff2|ttf|map)$")) {
                        return;
                    }

                    if ("/".equals(path) || "/index.html".equals(path) || "/favicon.ico".equals(path)) {
                        return;
                    }

                    // 其他接口，必须登录
                    StpUtil.checkLogin();
                }))
                .addPathPatterns("/**");
    }
}
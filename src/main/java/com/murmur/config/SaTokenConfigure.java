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
                    // OPTIONS 预检请求，直接放行
                    if ("OPTIONS".equalsIgnoreCase(SaHolder.getRequest().getMethod())) {
                        return;
                    }

                    // 取当前请求路径
                    String path = SaHolder.getRequest().getRequestPath();


                    // 白名单：精确匹配
                    if ("/login".equals(path) || "/register".equals(path)
                            || "/error".equals(path) || "/mail/test".equals(path)
                            || "/auth/email/send".equals(path) || "/auth/email/login".equals(path)
                            || "/test".equals(path) || "/rag/status".equals(path)) {
                        return;
                    }

                    // 白名单：前缀匹配 /chat
                    if (path.startsWith("/chat")) {
                        return;
                    }

                    // 静态资源放行
                    if (path.matches(".*\\.(js|css|png|jpg|jpeg|gif|svg|ico|woff|woff2|ttf|map)$")) {
                        return;
                    }

                    // 首页放行
                    if ("/".equals(path) || "/index.html".equals(path) || "/favicon.ico".equals(path)) {
                        return;
                    }

                    // 其他接口，必须登录
                    StpUtil.checkLogin();
                }))
                .addPathPatterns("/**");
    }
}
package com.murmur.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 密码加密工具类
 * - 登录时：PasswordUtil.matches(明文, 数据库密文) 返回 true/false
 */
public class PasswordUtil {

    // 全局单例，线程安全
    private static final BCryptPasswordEncoder ENCODER = new BCryptPasswordEncoder();

    /**
     * 加密明文密码
     * @param raw 明文密码
     * @return BCrypt 密文（$2a$10$ 开头，60 位长度）
     */
    public static String encode(String raw) {
        return ENCODER.encode(raw);
    }

    /**
     * 校验明文密码是否匹配已加密的密码
     * @param raw 用户输入的明文
     * @param hashed 数据库中存的密文
     * @return 匹配返回 true，不匹配返回 false
     */
    public static boolean matches(String raw, String hashed) {
        // 任意一个为 null 都返回 false，避免空指针
        if (raw == null || hashed == null) return false;
        return ENCODER.matches(raw, hashed);
    }
}
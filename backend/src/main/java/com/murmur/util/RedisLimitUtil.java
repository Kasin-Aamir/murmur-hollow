package com.murmur.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.concurrent.TimeUnit;

/**
 * 1. 用户每日聊天轮次计数（用于每日 20 轮上限）
 * 2. 全局每日 Token 累加（用于每日 50 万 Token 熔断）
 * 3. 每天 0 点自动重置（通过 Redis 过期时间实现）
 * Key 设计：
 * - limit:chat:{userId}:{日期}     用户每日聊天次数
 * - limit:token:global:{日期}      全站每日 Token 用量
 */
@Component
public class RedisLimitUtil {

    @Autowired
    private StringRedisTemplate redis;   // Spring 自动注入的 Redis 客户端

    /**
     * @param userId 用户 ID
     * @return 今日已用次数（+1 后的值）
     */
    public long incrUserChat(Long userId) {
        // Key 包含日期，每日自动更换
        String key = "limit:chat:" + userId + ":" + LocalDate.now();

        // INCR 是原子操作，多线程安全
        Long v = redis.opsForValue().increment(key);

        // 返回 1 表示当天首次使用，为 Key 设置过期时间（至当日 24 点）
        if (v != null && v == 1) {
            redis.expire(key, secondsUntilMidnight(), TimeUnit.SECONDS);
        }
        return v == null ? 0 : v;
    }

    /**
     * @param userId 用户 ID
     * @return 已用次数，没有记录返回 0
     */
    public long getUserChat(Long userId) {
        String key = "limit:chat:" + userId + ":" + LocalDate.now();
        String v = redis.opsForValue().get(key);
        return v == null ? 0 : Long.parseLong(v);
    }

    /**
     * @param tokens 本次消耗的 Token 数
     * @return 今日累计 Token 数
     */
    public long addGlobalToken(long tokens) {
        String key = "limit:token:global:" + LocalDate.now();
        Long v = redis.opsForValue().increment(key, tokens);
        if (v != null && v == tokens) {
            // 第一次累加时设置过期时间
            redis.expire(key, secondsUntilMidnight(), TimeUnit.SECONDS);
        }
        return v == null ? 0 : v;
    }

    /**
     */
    public long getGlobalToken() {
        String key = "limit:token:global:" + LocalDate.now();
        String v = redis.opsForValue().get(key);
        return v == null ? 0 : Long.parseLong(v);
    }

    // 登录失败计数

    /**
     * 登录失败次数 +1
     * Key 15 分钟自动过期
     */
    public long incrLoginFail(String ip) {
        String key = "limit:loginfail:" + ip;
        Long v = redis.opsForValue().increment(key);
        if (v != null && v == 1) {
            redis.expire(key, 15, TimeUnit.MINUTES);
        }
        return v == null ? 0 : v;
    }

    /**
     * 查询当前 IP 的登录失败次数
     */
    public long getLoginFail(String ip) {
        String key = "limit:loginfail:" + ip;
        String v = redis.opsForValue().get(key);
        return v == null ? 0 : Long.parseLong(v);
    }

    /**
     */
    public void clearLoginFail(String ip) {
        String key = "limit:loginfail:" + ip;
        redis.delete(key);
    }

    /**
     * Key 1 小时自动过期
     */
    public long incrRegister(String ip) {
        String key = "limit:register:" + ip;
        Long v = redis.opsForValue().increment(key);
        if (v != null && v == 1) {
            redis.expire(key, 24, TimeUnit.HOURS);
        }
        return v == null ? 0 : v;
    }

    /**
     * 用于给 Redis Key 设置过期时间（到点自动清理，实现"每日重置"）
     */
    private long secondsUntilMidnight() {
        LocalDateTime midnight = LocalDateTime.of(LocalDate.now().plusDays(1), LocalTime.MIDNIGHT);
        return Duration.between(LocalDateTime.now(), midnight).getSeconds();
    }

    // 邮箱验证码

    /**
     * 保存邮箱验证码（5 分钟有效期）
     */
    public void saveEmailCode(String email, String code) {
        String key = "auth:email:code:" + email;
        redis.opsForValue().set(key, code, 5, TimeUnit.MINUTES);
    }

    /**
     * 获取邮箱验证码
     */
    public String getEmailCode(String email) {
        String key = "auth:email:code:" + email;
        return redis.opsForValue().get(key);
    }

    /**
     * 删除邮箱验证码（登录成功后清掉）
     */
    public void deleteEmailCode(String email) {
        String key = "auth:email:code:" + email;
        redis.delete(key);
    }

    /**
     * 检查邮箱是否 60 秒内已发送过
     */
    public boolean canSendEmailCode(String email) {
        String key = "auth:email:limit:" + email;
        // setIfAbsent：key 不存在才设置，返回 true 表示获取发送锁成功
        Boolean ok = redis.opsForValue().setIfAbsent(key, "1", 60, TimeUnit.SECONDS);
        return Boolean.TRUE.equals(ok);
    }

    // 改邮箱专用验证码（跟登录验证码完全独立，key 不冲突）

    /**
     * 保存改邮箱验证码（5 分钟有效期）
     */
    public void saveEmailChangeCode(String email, String code) {
        String key = "auth:email:change:code:" + email;
        redis.opsForValue().set(key, code, 5, TimeUnit.MINUTES);
    }

    /**
     * 获取改邮箱验证码
     */
    public String getEmailChangeCode(String email) {
        String key = "auth:email:change:code:" + email;
        return redis.opsForValue().get(key);
    }

    /**
     */
    public void deleteEmailChangeCode(String email) {
        String key = "auth:email:change:code:" + email;
        redis.delete(key);
    }

    /**
     * 检查改邮箱验证码是否 60 秒内已发送过
     */
    public boolean canSendEmailChangeCode(String email) {
        String key = "auth:email:change:limit:" + email;
        Boolean ok = redis.opsForValue().setIfAbsent(key, "1", 60, TimeUnit.SECONDS);
        return Boolean.TRUE.equals(ok);
    }

    // 改邮箱 - 旧邮箱验证码（第一步用）

    public void saveOldEmailCode(String email, String code) {
        redis.opsForValue().set("auth:email:change:old:code:" + email, code, 5, TimeUnit.MINUTES);
    }

    public String getOldEmailCode(String email) {
        return redis.opsForValue().get("auth:email:change:old:code:" + email);
    }

    public void deleteOldEmailCode(String email) {
        redis.delete("auth:email:change:old:code:" + email);
    }

    public boolean canSendOldEmailCode(String email) {
        Boolean ok = redis.opsForValue().setIfAbsent(
                "auth:email:change:old:limit:" + email, "1", 60, TimeUnit.SECONDS);
        return Boolean.TRUE.equals(ok);
    }

    // 改邮箱 - 通行证（第一步通过后发放，第二步凭它执行）

    public void saveEmailChangePass(Long userId) {
        redis.opsForValue().set("auth:email:change:pass:" + userId, "1", 10, TimeUnit.MINUTES);
    }

    public boolean hasEmailChangePass(Long userId) {
        return Boolean.TRUE.equals(redis.hasKey("auth:email:change:pass:" + userId));
    }

    public void deleteEmailChangePass(Long userId) {
        redis.delete("auth:email:change:pass:" + userId);
    }

    // 设置密码 - 验证码（邮箱用户专用）

    public void saveSetPwdCode(String email, String code) {
        redis.opsForValue().set("auth:setpwd:code:" + email, code, 5, TimeUnit.MINUTES);
    }

    public String getSetPwdCode(String email) {
        return redis.opsForValue().get("auth:setpwd:code:" + email);
    }

    public void deleteSetPwdCode(String email) {
        redis.delete("auth:setpwd:code:" + email);
    }

    public boolean canSendSetPwdCode(String email) {
        Boolean ok = redis.opsForValue().setIfAbsent(
                "auth:setpwd:limit:" + email, "1", 60, TimeUnit.SECONDS);
        return Boolean.TRUE.equals(ok);
    }

    public long incrEmailCodeError(String email) {
        String key = "email:code:error:" + email;
        Long v = redis.opsForValue().increment(key);
        if (v != null && v == 1) {
            redis.expire(key, 10, TimeUnit.MINUTES);
        }
        return v == null ? 0 : v;
    }

    public long getEmailCodeError(String email) {
        String key = "email:code:error:" + email;
        String v = redis.opsForValue().get(key);
        return v == null ? 0 : Long.parseLong(v);
    }

    public void clearEmailCodeError(String email) {
        redis.delete("email:code:error:" + email);
    }
}
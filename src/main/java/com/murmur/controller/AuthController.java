package com.murmur.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.murmur.entity.Users;
import com.murmur.service.InviteCodeService;
import com.murmur.service.MailService;
import com.murmur.service.UsersService;
import com.murmur.util.PasswordUtil;
import com.murmur.util.RedisLimitUtil;
import com.murmur.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.regex.Pattern;

/**
 * 邮箱验证码登录 / 自动注册
 * 免密，邮箱 + 6 位验证码
 */
@Slf4j
@RestController
public class AuthController {

    // 邮箱格式校验正则
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$");

    private static final Random RANDOM = new Random();

    @Autowired
    private MailService mailService;

    @Autowired
    private RedisLimitUtil redisLimitUtil;

    @Autowired
    private UsersService usersService;

    @Autowired
    private InviteCodeService inviteCodeService;

    /** 邀请码开关：false = 已下线（开放注册） */
    @Value("${register.invite-required:false}")
    private boolean inviteRequired;

    /**
     * 发送邮箱验证码
     * 请求体：{ "email": "xxx@qq.com" }
     */
    @RequestMapping("/auth/email/send")
    public Result sendCode(@RequestBody Map<String, String> req) {
        String email = req.get("email");
        if (email == null || email.trim().isEmpty()) {
            return Result.error("请输入邮箱");
        }
        email = email.trim().toLowerCase();

        // 1. 校验邮箱格式
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            return Result.error("邮箱格式不正确");
        }

        // 2. 频率限制：60 秒内只能发一次
        if (!redisLimitUtil.canSendEmailCode(email)) {
            return Result.error("发送太频繁，请 60 秒后再试");
        }

        // 3. 生成 6 位验证码
        String code = String.format("%06d", RANDOM.nextInt(1000000));

        // 4. 存 Redis（5 分钟）
        redisLimitUtil.saveEmailCode(email, code);

        // 5. 发邮件
        boolean ok = mailService.sendVerifyCode(email, code);
        if (!ok) {
            return Result.error("邮件发送失败，请稍后再试");
        }

        log.info("验证码已发送: {}", email);
        return Result.success("验证码已发送，5 分钟内有效");
    }

    /**
     * 邮箱验证码登录（不存在则自动注册）
     * 请求体：{ "email": "xxx@qq.com", "code": "123456" }
     */
    @RequestMapping("/auth/email/login")
    public Result loginByEmail(@RequestBody Map<String, String> req) {
        String email = req.get("email");
        String code = req.get("code");

        if (email == null || email.trim().isEmpty()) {
            return Result.error("请输入邮箱");
        }
        if (code == null || code.trim().isEmpty()) {
            return Result.error("请输入验证码");
        }
        email = email.trim().toLowerCase();
        code = code.trim();

        // 1. 校验邮箱格式
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            return Result.error("邮箱格式不正确");
        }

        // 2. 🚀 先看是否已被锁（错误 5 次锁 10 分钟）
        if (redisLimitUtil.getEmailCodeError(email) >= 5) {
            return Result.error("验证码错误次数过多，请 10 分钟后再试");
        }

        // 3. 从 Redis 取验证码
        String savedCode = redisLimitUtil.getEmailCode(email);
        if (savedCode == null) {
            return Result.error("验证码已过期，请重新发送");
        }

        // 4. 校验验证码
        if (!savedCode.equals(code)) {
            // 🚀 错误计数 +1
            redisLimitUtil.incrEmailCodeError(email);
            return Result.error("验证码不正确");
        }

        // 5. 校验通过 → 清除错误计数 + 删掉验证码
        redisLimitUtil.clearEmailCodeError(email);
        redisLimitUtil.deleteEmailCode(email);

        // 6. 查用户（按邮箱）
        Users user = usersService.getOne(new LambdaQueryWrapper<Users>()
                .eq(Users::getEmail, email));

        boolean isNewUser = false;

        if (user == null) {
            // 新用户：邀请码开关打开时必须带邀请码（默认已下线，开放注册）
            String inviteCode = req.get("inviteCode");
            if (inviteRequired) {
                if (inviteCode == null || inviteCode.trim().isEmpty()) {
                    return Result.error("新用户注册需要邀请码");
                }
                if (!inviteCodeService.isAvailable(inviteCode)) {
                    return Result.error("邀请码无效或已被使用");
                }
            }

            // 不存在 → 自动注册
            user = new Users();
            user.setEmail(email);
            user.setUsername(generateUsername(email));
            user.setNickname("新朋友");
            user.setPassword(PasswordUtil.encode(randomPassword()));
            user.setType(0);
            user.setRegisterTime(LocalDateTime.now());
            user.setDeleted(0);
            usersService.save(user);

            // 标记邀请码已用（邀请码下线时跳过）
            if (inviteRequired) {
                inviteCodeService.markUsed(inviteCode, user.getId().longValue());
            }

            isNewUser = true;
            log.info("新用户自动注册: {}", email);
        }

        // 7. 登录
        StpUtil.login(user.getId());

        Map<String, Object> data = new HashMap<>();
        data.put("token", StpUtil.getTokenValue());
        data.put("user", user);
        data.put("isNewUser", isNewUser);

        return Result.success(isNewUser ? "注册成功" : "登录成功", data);
    }

    /**
     * 生成用户名（邮箱前缀 + 4 位随机数，避免冲突）
     */
    private String generateUsername(String email) {
        String prefix = email.split("@")[0];
        prefix = prefix.replaceAll("[^a-zA-Z0-9]", "");
        if (prefix.length() > 10) {
            prefix = prefix.substring(0, 10);
        }
        if (prefix.isEmpty()) {
            prefix = "user";
        }
        return prefix + "_" + (1000 + RANDOM.nextInt(9000));
    }

    /**
     * 生成随机密码（用户不会用到，但数据库表字段需要）
     */
    private String randomPassword() {
        return System.currentTimeMillis() + "_" + RANDOM.nextInt(100000);
    }


}
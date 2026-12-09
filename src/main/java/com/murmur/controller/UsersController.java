package com.murmur.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.murmur.entity.Userinfo;
import com.murmur.entity.Users;
import com.murmur.service.InviteCodeService;
import com.murmur.service.MailService;
import com.murmur.service.UserinfoService;
import com.murmur.service.UsersService;
import com.murmur.util.PasswordUtil;
import com.murmur.util.Result;
import lombok.extern.slf4j.Slf4j;   // 🚀 新增
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import com.murmur.util.IpUtil;
import com.murmur.util.RedisLimitUtil;

import java.util.*;

@Slf4j   // 🚀 新增：加了这个才有 log 对象
@RestController
public class UsersController {

    @Autowired
    private UsersService usersService;

    @Autowired
    private UserinfoService userinfoService;

    @Autowired
    private RedisLimitUtil redisLimitUtil;

    @Autowired
    private MailService mailService;

    @Autowired
    private InviteCodeService inviteCodeService;

    /** 邀请码开关：false = 已下线（开放注册）；改配置即可恢复，无需改代码 */
    @Value("${register.invite-required:false}")
    private boolean inviteRequired;

    private static final java.util.Random RANDOM = new java.util.Random();

    /**
     * 🚀 登录接口（带 IP 防爆破）
     */
    @RequestMapping("/login")
    public Result login(@RequestBody Users user) {
        String ip = IpUtil.getClientIp();

        // 🚀 检查是否已被锁
        long failCount = redisLimitUtil.getLoginFail(ip);
        if (failCount >= 5) {
            return Result.error("登录失败次数过多，请 15 分钟后再试");
        }

        // 🚀 校验用户名密码
        Users u = usersService.login(user);
        if (u == null) {
            long newFail = redisLimitUtil.incrLoginFail(ip);
            long remain = 5 - newFail;
            if (remain <= 0) {
                return Result.error("登录失败次数过多，账号已锁定 15 分钟");
            }
            return Result.error("用户名或密码错误（还可尝试 " + remain + " 次）");
        }

        // 🚀 登录成功 → 清空失败计数
        redisLimitUtil.clearLoginFail(ip);

        StpUtil.login(u.getId());
        Map<String, Object> data = new HashMap<>();
        data.put("token", StpUtil.getTokenValue());
        data.put("user", u);
        return Result.success("登录成功", data);
    }

    /**
     * 查询用户详情
     */
    @RequestMapping("/userInfo")
    public Result userInfo(Integer id) {
        LambdaQueryWrapper<Userinfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Userinfo::getUserid, id);
        List<Userinfo> userinfos = userinfoService.list(wrapper);
        if (userinfos.size() > 0) {
            return Result.success("查询成功", userinfos.get(0));
        } else {
            return Result.error("失败");
        }
    }

    /**
     * 用户列表（管理端用）
     */
    @RequestMapping("/userList")
    public Result userList() {
        return Result.success("成功", usersService.list());
    }


    /**
     * 🚀 注册接口（带 IP 限流 + 邀请码校验）
     */
    @RequestMapping("/register")
    public Result register(@RequestBody Users users) {
        String ip = IpUtil.getClientIp();

        // 🚀 注册频率限制
        long regCount = redisLimitUtil.incrRegister(ip);
        if (regCount > 3) {
            return Result.error("今日注册次数已达上限，请明天再试");
        }

        // 🚀 邀请码校验（register.invite-required=false 时整段跳过）
        if (inviteRequired) {
            String inviteCode = users.getInviteCode();
            if (inviteCode == null || inviteCode.trim().isEmpty()) {
                return Result.error("请输入邀请码");
            }
            if (!inviteCodeService.isAvailable(inviteCode)) {
                return Result.error("邀请码无效或已被使用");
            }
        }

        // 用户名校验：只允许字母、数字、下划线，4-20 位
        String username = users.getUsername();
        if (username == null || !username.trim().matches("^[a-zA-Z0-9_]{4,20}$")) {
            return Result.error("用户名只能包含字母、数字、下划线，长度 4-20 位");
        }

        // 🚀 密码长度校验
        String password = users.getPassword();
        if (password == null || password.length() < 6) {
            return Result.error("密码至少 6 位");
        }

        users.setUsername(username.trim());
        users.setPassword(PasswordUtil.encode(password));
        users.setType(0);
        users.setRegisterTime(java.time.LocalDateTime.now());
        users.setDeleted(0);
        // nickname / email 自动从 JSON 映射，不用手动 set

        boolean b = usersService.save(users);
        if (!b) {
            return Result.error("注册失败");
        }

        // 🚀 注册成功后，标记邀请码已用（邀请码下线时跳过）
        if (inviteRequired) {
            inviteCodeService.markUsed(users.getInviteCode(), users.getId().longValue());
        }

        return Result.success("注册成功");
    }

    /**
     * 🚀 修改个人资料
     * 只允许改 nickname、email
     * 不允许改 username（登录凭证）、password（单独接口）、registerTime、deleted
     */
    @RequestMapping("/user/update")
    public Result updateProfile(@RequestBody Users req) {
        Long userId = StpUtil.getLoginIdAsLong();

        Users user = usersService.getById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }

        // 🚀 只更新允许的字段
        if (req.getNickname() != null) {
            String nick = req.getNickname().trim();
            if (nick.length() > 20) {
                return Result.error("昵称不能超过 20 个字");
            }
            user.setNickname(nick.isEmpty() ? null : nick);
        }

        if (req.getEmail() != null) {
            String email = req.getEmail().trim();
            if (!email.isEmpty() && !email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
                return Result.error("邮箱格式不正确");
            }
            user.setEmail(email.isEmpty() ? null : email);
        }

        usersService.updateById(user);

        // 🚀 返回更新后的用户（密码字段自动隐藏）
        return Result.success("保存成功", user);
    }


    /**
     * 🚀 注销账号（软删除）
     */
    @RequestMapping("/user/delete")
    public Result deleteAccount() {
        Long userId = StpUtil.getLoginIdAsLong();

        Users user = usersService.getById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }

        // 🚀 username / password 保留（3 天内可恢复）
        user.setNickname("已注销用户");
        user.setEmail("");
        user.setDeleted(1);
        user.setDeleteTime(java.time.LocalDateTime.now());
        usersService.updateById(user);

        // 🚀 踢下线
        StpUtil.logout(userId);

        log.info("用户注销: userId={}", userId);
        return Result.success("账号已注销");
    }

    /**
     * 🚀 退出登录
     */
    @RequestMapping("/logout")
    public Result logout() {
        StpUtil.logout();
        return Result.success("已退出登录");
    }

    /**
     * 🚀 修改昵称（独立接口）
     */
    @RequestMapping("/user/nickname")
    public Result updateNickname(@RequestBody Map<String, String> req) {
        Long userId = StpUtil.getLoginIdAsLong();
        String nickname = req.get("nickname");

        if (nickname == null || nickname.trim().isEmpty()) {
            return Result.error("昵称不能为空");
        }
        nickname = nickname.trim();
        if (nickname.length() > 20) {
            return Result.error("昵称不能超过 20 个字");
        }

        Users user = usersService.getById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }

        user.setNickname(nickname);
        usersService.updateById(user);

        log.info("昵称修改: userId={}, nickname={}", userId, nickname);
        return Result.success("保存成功", user);
    }


    /**
     * 🚀 给"当前邮箱"发送验证码（改邮箱第一步：证明你是账号主人）
     */
    @RequestMapping("/user/email/send-old-code")
    public Result sendOldEmailCode() {
        Long userId = StpUtil.getLoginIdAsLong();
        Users me = usersService.getById(userId);
        if (me == null) {
            return Result.error("用户不存在");
        }

        String oldEmail = me.getEmail();
        if (oldEmail == null || oldEmail.trim().isEmpty()) {
            return Result.error("当前账号未绑定邮箱，请使用密码验证");
        }
        oldEmail = oldEmail.trim().toLowerCase();

        if (!redisLimitUtil.canSendOldEmailCode(oldEmail)) {
            return Result.error("发送太频繁，请 60 秒后再试");
        }

        String code = String.format("%06d", RANDOM.nextInt(1000000));
        redisLimitUtil.saveOldEmailCode(oldEmail, code);

        if (!mailService.sendVerifyCode(oldEmail, code)) {
            return Result.error("邮件发送失败，请稍后再试");
        }

        log.info("旧邮箱验证码已发送: userId={}", userId);
        return Result.success("验证码已发送到当前邮箱，5 分钟内有效");
    }

    /**
     * 🚀 验证旧身份（改邮箱第一步）：有邮箱走验证码，无邮箱走密码
     * 请求体：{ "code": "123456" }  或  { "password": "xxx" }
     */
    @RequestMapping("/user/email/verify-old")
    public Result verifyOldIdentity(@RequestBody Map<String, String> req) {
        Long userId = StpUtil.getLoginIdAsLong();
        Users me = usersService.getById(userId);
        if (me == null) {
            return Result.error("用户不存在");
        }

        String oldEmail = me.getEmail();
        boolean hasOldEmail = oldEmail != null && !oldEmail.trim().isEmpty();

        if (hasOldEmail) {
            // 走邮箱验证码
            String code = req.get("code");
            if (code == null || code.trim().isEmpty()) {
                return Result.error("请输入旧邮箱验证码");
            }
            String saved = redisLimitUtil.getOldEmailCode(oldEmail.trim().toLowerCase());
            if (saved == null) {
                return Result.error("验证码已过期，请重新发送");
            }
            if (!saved.equals(code.trim())) {
                return Result.error("验证码不正确");
            }
            redisLimitUtil.deleteOldEmailCode(oldEmail.trim().toLowerCase());
        } else {
            // 走密码
            String password = req.get("password");
            if (password == null || password.isEmpty()) {
                return Result.error("请输入登录密码");
            }
            if (!PasswordUtil.matches(password, me.getPassword())) {
                return Result.error("密码不正确");
            }
        }

        // 通过 → 发通行证
        redisLimitUtil.saveEmailChangePass(userId);
        log.info("改邮箱身份验证通过: userId={}, 方式={}", userId, hasOldEmail ? "邮箱" : "密码");
        return Result.success("验证通过");
    }

    /**
     * 🚀 给新邮箱发送验证码（改邮箱专用）
     * 请求体：{ "email": "new@xxx.com" }
     */
    @RequestMapping("/user/email/send-code")
    public Result sendEmailChangeCode(@RequestBody Map<String, String> req) {

        Long userId = StpUtil.getLoginIdAsLong();

        // 🚀 必须持有通行证才能改邮箱
        if (!redisLimitUtil.hasEmailChangePass(userId)) {
            return Result.error("请先验证身份");
        }

        String email = req.get("email");
        if (email == null || email.trim().isEmpty()) {
            return Result.error("请输入新邮箱");
        }
        email = email.trim().toLowerCase();

        // 1. 格式校验
        if (!email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            return Result.error("邮箱格式不正确");
        }

        // 2. 不能跟当前邮箱一样
        Users me = usersService.getById(userId);
        if (me == null) {
            return Result.error("用户不存在");
        }
        if (email.equals(me.getEmail())) {
            return Result.error("新邮箱和当前邮箱相同");
        }

        // 3. 是否已被其他账号绑定
        Users other = usersService.getOne(new LambdaQueryWrapper<Users>()
                .eq(Users::getEmail, email));
        if (other != null && !other.getId().equals(userId)) {
            return Result.error("该邮箱已被其他账号绑定");
        }

        // 4. 60 秒频率限制
        if (!redisLimitUtil.canSendEmailChangeCode(email)) {
            return Result.error("发送太频繁，请 60 秒后再试");
        }

        // 5. 生成 6 位验证码
        String code = String.format("%06d", RANDOM.nextInt(1000000));
        redisLimitUtil.saveEmailChangeCode(email, code);

        // 6. 发邮件
        boolean ok = mailService.sendVerifyCode(email, code);
        if (!ok) {
            return Result.error("邮件发送失败，请稍后再试");
        }

        log.info("改邮箱验证码已发送: {}", email);
        return Result.success("验证码已发送，5 分钟内有效");
    }

    /**
     * 🚀 修改邮箱（验码后更新）
     * 请求体：{ "email": "new@xxx.com", "code": "123456" }
     */
    @RequestMapping("/user/email")
    public Result changeEmail(@RequestBody Map<String, String> req) {
        Long userId = StpUtil.getLoginIdAsLong();
        // 🚀 必须持有通行证才能给新邮箱发码
        if (!redisLimitUtil.hasEmailChangePass(userId)) {
            return Result.error("请先验证身份");
        }

        String email = req.get("email");
        String code = req.get("code");

        if (email == null || email.trim().isEmpty()) {
            return Result.error("请输入新邮箱");
        }
        if (code == null || code.trim().isEmpty()) {
            return Result.error("请输入验证码");
        }
        email = email.trim().toLowerCase();
        code = code.trim();

        // 1. 从 Redis 取验证码
        String savedCode = redisLimitUtil.getEmailChangeCode(email);
        if (savedCode == null) {
            return Result.error("验证码已过期，请重新发送");
        }
        if (!savedCode.equals(code)) {
            return Result.error("验证码不正确");
        }

        // 2. 校验通过 → 删码（防复用）
        redisLimitUtil.deleteEmailChangeCode(email);

        // 3. 更新邮箱
        Users user = usersService.getById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }

        // 🚀 先记下旧邮箱（更新后就没法拿了）
        String oldEmail = user.getEmail();

        user.setEmail(email);
        usersService.updateById(user);

        // 🚀 异步给旧邮箱发变更通知（不阻塞主流程，失败也不影响）
        if (oldEmail != null && !oldEmail.trim().isEmpty()) {
            final String finalOldEmail = oldEmail.trim();
            final String finalNewEmail = email;
            java.util.concurrent.CompletableFuture.runAsync(() -> {
                try {
                    mailService.sendEmailChangeNotice(finalOldEmail, finalNewEmail);
                } catch (Exception e) {
                    log.warn("改邮箱通知发送失败: {}", e.getMessage());
                }
            });
        }

        // 🚀 日志脱敏：不打完整新邮箱
        log.info("邮箱修改成功: userId={}", userId);
        return Result.success("邮箱修改成功", user);

    }


    /**
     * 🚀 查询账号安全信息（判断走"修改密码"还是"设置密码"）
     */
    @RequestMapping("/user/security-info")
    public Result securityInfo() {
        Long userId = StpUtil.getLoginIdAsLong();
        Users me = usersService.getById(userId);
        if (me == null) {
            return Result.error("用户不存在");
        }

        Map<String, Object> data = new HashMap<>();
        // null 视为 1（老数据兜底）
        Integer ps = me.getPasswordSet();
        boolean hasPassword = ps == null || ps == 1;
        data.put("hasPassword", hasPassword);
        data.put("email", me.getEmail());

        return Result.success("查询成功", data);
    }

    /**
     * 🚀 修改密码（有密码用户）：旧密码 + 新密码
     * 请求体：{ "oldPassword": "xxx", "newPassword": "yyy" }
     */
    @RequestMapping("/user/password/change")
    public Result changePassword(@RequestBody Map<String, String> req) {
        Long userId = StpUtil.getLoginIdAsLong();
        String oldPassword = req.get("oldPassword");
        String newPassword = req.get("newPassword");

        if (oldPassword == null || oldPassword.isEmpty()) {
            return Result.error("请输入旧密码");
        }
        if (newPassword == null || newPassword.length() < 6) {
            return Result.error("新密码至少 6 位");
        }
        if (newPassword.equals(oldPassword)) {
            return Result.error("新密码不能和旧密码相同");
        }

        Users user = usersService.getById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }

        // 校验旧密码
        if (!PasswordUtil.matches(oldPassword, user.getPassword())) {
            return Result.error("旧密码不正确");
        }

        // 更新
        user.setPassword(PasswordUtil.encode(newPassword));
        user.setPasswordSet(1);
        usersService.updateById(user);

        // 🚀 踢下线（旧 token 全部失效）
        StpUtil.logout(userId);

        log.info("密码修改成功，已强制登出: userId={}", userId);
        return Result.success("密码修改成功，请重新登录");
    }

    /**
     * 🚀 给"当前邮箱"发送验证码（设置密码用）
     */
    @RequestMapping("/user/password/send-code")
    public Result sendSetPwdCode() {
        Long userId = StpUtil.getLoginIdAsLong();
        Users me = usersService.getById(userId);
        if (me == null) {
            return Result.error("用户不存在");
        }

        String email = me.getEmail();
        if (email == null || email.trim().isEmpty()) {
            return Result.error("账号未绑定邮箱，无法设置密码");
        }
        email = email.trim().toLowerCase();

        if (!redisLimitUtil.canSendSetPwdCode(email)) {
            return Result.error("发送太频繁，请 60 秒后再试");
        }

        String code = String.format("%06d", RANDOM.nextInt(1000000));
        redisLimitUtil.saveSetPwdCode(email, code);

        if (!mailService.sendVerifyCode(email, code)) {
            return Result.error("邮件发送失败，请稍后再试");
        }

        log.info("设置密码验证码已发送: userId={}", userId);
        return Result.success("验证码已发送到当前邮箱，5 分钟内有效");
    }

    /**
     * 🚀 设置密码（邮箱用户）：验证码 + 新密码
     * 请求体：{ "code": "123456", "newPassword": "yyy" }
     */
    @RequestMapping("/user/password/set")
    public Result setPassword(@RequestBody Map<String, String> req) {
        Long userId = StpUtil.getLoginIdAsLong();
        String code = req.get("code");
        String newPassword = req.get("newPassword");

        if (code == null || code.trim().isEmpty()) {
            return Result.error("请输入验证码");
        }
        if (newPassword == null || newPassword.length() < 6) {
            return Result.error("新密码至少 6 位");
        }

        Users user = usersService.getById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }

        String email = user.getEmail();
        if (email == null || email.trim().isEmpty()) {
            return Result.error("账号未绑定邮箱");
        }
        email = email.trim().toLowerCase();

        // 校验验证码
        String saved = redisLimitUtil.getSetPwdCode(email);
        if (saved == null) {
            return Result.error("验证码已过期，请重新发送");
        }
        if (!saved.equals(code.trim())) {
            return Result.error("验证码不正确");
        }
        redisLimitUtil.deleteSetPwdCode(email);

        // 更新
        user.setPassword(PasswordUtil.encode(newPassword));
        user.setPasswordSet(1);
        usersService.updateById(user);

        // 🚀 踢下线（旧 token 全部失效）
        StpUtil.logout(userId);

        log.info("密码设置成功，已强制登出: userId={}", userId);
        return Result.success("密码设置成功，请重新登录");
    }

}
package com.murmur.service.impl;

import com.murmur.service.MailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.InternetAddress;

/**
 * 邮件服务实现类
 */
@Slf4j
@Service
public class MailServiceImpl implements MailService {

    // Spring Boot 自动注入的邮件发送器
    @Autowired
    private JavaMailSender mailSender;

    // 发件人邮箱（从配置读）
    @Value("${spring.mail.username}")
    private String fromEmail;

    @Override
    public boolean sendVerifyCode(String toEmail, String code) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(getFrom());              // 发件人（显示名 = Murmur）
            message.setTo(toEmail);                  // 收件人
            message.setSubject("Murmur · 登录验证码"); // 标题
            message.setText(buildContent(code));     // 正文

            mailSender.send(message);
            log.info("验证码邮件已发送: {}", toEmail);
            return true;
        } catch (Exception e) {
            // 只打异常类型，不打 message（可能带邮箱信息）
            log.error("发送邮件失败: {}", e.getClass().getSimpleName());
            return false;
        }
    }

    /**
     * 构造带显示名的发件人（收件人看到的是"Murmur"而不是邮箱地址）
     */
    private String getFrom() {
        try {
            return new InternetAddress(fromEmail, "Murmur").toString();
        } catch (Exception e) {
            // 构造失败就退回纯邮箱
            return fromEmail;
        }
    }

    /**
     * 构造邮件正文（验证码）
     */
    private String buildContent(String code) {
        return "尊敬的用户，您好：\n\n"
                + "您正在登录 Murmur，验证码为：\n\n"
                + "    " + code + "\n\n"
                + "验证码 5 分钟内有效，请勿泄露给他人。\n\n"
                + "如果这不是您本人操作，请忽略这封邮件。\n\n"
                + "——\n"
                + "Murmur · 树洞\n"
                + "让每一句话都被温柔接住\n"
                + "https://murmur.local";
    }



    @Override
    public void sendEmailChangeNotice(String oldEmail, String newEmail) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(getFrom());
            message.setTo(oldEmail);
            message.setSubject("Murmur · 邮箱变更通知");
            message.setText(buildChangeNotice(newEmail));

            mailSender.send(message);
            log.info("邮箱变更通知已发送: {}", maskEmail(oldEmail));
        } catch (Exception e) {
            log.error("发送邮箱变更通知失败: {}", e.getClass().getSimpleName());
        }
    }

    /**
     * 构造邮箱变更通知正文
     */
    private String buildChangeNotice(String newEmail) {
        return "尊敬的用户，您好：\n\n"
                + "您的 Murmur 账号邮箱已被变更为：\n\n"
                + "    " + maskEmail(newEmail) + "\n\n"
                + "【如果这是您本人操作】\n"
                + "请忽略这封邮件。\n\n"
                + "【如果这不是您操作的】\n"
                + "您的账号可能存在安全风险，请立即：\n"
                + "1. 重新登录 Murmur\n"
                + "2. 修改登录密码\n"
                + "3. 如无法登录，请联系客服\n\n"
                + "——\n"
                + "Murmur · 树洞\n"
                + "让每一句话都被温柔接住\n"
                + "https://murmur.local";
    }

    /**
     * 邮箱打码：user@example.com → use***@example.com
     */
    private String maskEmail(String email) {
        if (email == null || email.isEmpty()) {
            return "";
        }
        int at = email.indexOf('@');
        if (at <= 3) {
            return email;
        }
        return email.substring(0, 3) + "***" + email.substring(at);
    }
}
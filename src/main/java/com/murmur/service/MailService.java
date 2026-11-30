package com.murmur.service;

/**
 * 邮件服务接口
 * 负责：发送各类邮件（目前只有验证码）
 */
public interface MailService {

    /**
     * 发送验证码邮件
     *
     * @param toEmail 收件人邮箱
     * @param code    6 位验证码
     * @return 是否发送成功
     */
    boolean sendVerifyCode(String toEmail, String code);


    /**
     * 发送邮箱变更通知（发给旧邮箱）
     *
     * @param oldEmail 旧邮箱
     * @param newEmail 新邮箱
     */
    void sendEmailChangeNotice(String oldEmail, String newEmail);
}
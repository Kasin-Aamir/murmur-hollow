package com.murmur.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.murmur.entity.InviteCode;

/**
 * 邀请码服务
 */
public interface InviteCodeService extends IService<InviteCode> {

    /**
     * 校验邀请码是否可用
     * @param code 邀请码
     * @return 可用返回 true
     */
    boolean isAvailable(String code);

    /**
     * 使用邀请码（标记 used_by）
     * @param code 邀请码
     * @param userId 使用者ID
     */
    void markUsed(String code, Long userId);
}
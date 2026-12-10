package com.murmur.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.murmur.entity.InviteCode;

/**
 */
public interface InviteCodeService extends IService<InviteCode> {

    /**
     * @param code 邀请码
     * @return 可用返回 true
     */
    boolean isAvailable(String code);

    /**
     * @param code 邀请码
     * @param userId 使用者ID
     */
    void markUsed(String code, Long userId);
}
package com.murmur.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.murmur.entity.InviteCode;
import com.murmur.mapper.InviteCodeMapper;
import com.murmur.service.InviteCodeService;
import org.springframework.stereotype.Service;

/**
 * 邀请码服务实现
 */
@Service
public class InviteCodeServiceImpl extends ServiceImpl<InviteCodeMapper, InviteCode>
        implements InviteCodeService {

    @Override
    public boolean isAvailable(String code) {
        if (code == null || code.trim().isEmpty()) {
            return false;
        }
        InviteCode ic = this.getOne(new LambdaQueryWrapper<InviteCode>()
                .eq(InviteCode::getCode, code.trim()));
        if (ic == null) {
            return false;
        }
        // used_by 为 NULL 才可用
        return ic.getUsedBy() == null;
    }

    @Override
    public void markUsed(String code, Long userId) {
        InviteCode ic = this.getOne(new LambdaQueryWrapper<InviteCode>()
                .eq(InviteCode::getCode, code.trim()));
        if (ic != null) {
            ic.setUsedBy(userId);
            this.updateById(ic);
        }
    }
}
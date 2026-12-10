package com.murmur.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.murmur.entity.Users;
import com.murmur.service.UsersService;
import com.murmur.mapper.UsersMapper;
import com.murmur.util.PasswordUtil;
import org.springframework.stereotype.Service;

/**
 * @description 用户登录校验
 */
@Service
public class UsersServiceImpl extends ServiceImpl<UsersMapper, Users>
        implements UsersService {

    /**
     * 登录校验
     * @param users 前端传的用户名 + 明文密码
     * @return 校验通过返回 Users 对象，失败返回 null
     */
    @Override
    public Users login(Users users) {
        if (users == null) {
            return null;
        }

        LambdaQueryWrapper<Users> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Users::getUsername, users.getUsername());
        Users user = this.getOne(wrapper);

        if (user == null) {
            return null;
        }

        // BCrypt 密码校验
        if (!PasswordUtil.matches(users.getPassword(), user.getPassword())) {
            return null;
        }

        if (user.getDeleted() != null && user.getDeleted() == 1) {
            if (user.getDeleteTime() != null) {
                long days = java.time.Duration.between(
                        user.getDeleteTime(),
                        java.time.LocalDateTime.now()
                ).toDays();

                if (days < 3) {
                    user.setDeleted(0);
                    user.setDeleteTime(null);
                    if (user.getUsername().startsWith("已注销_")) {
                    }
                    this.updateById(user);
                    return user;
                } else {
                    return null;
                }
            }
        }

        return user;
    }
}
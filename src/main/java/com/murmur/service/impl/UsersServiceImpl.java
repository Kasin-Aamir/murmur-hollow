package com.murmur.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.murmur.entity.Users;
import com.murmur.service.UsersService;
import com.murmur.mapper.UsersMapper;
import com.murmur.util.Result;
import org.springframework.stereotype.Service;

/**
 * @author 辉
 * @description 针对表【users】的数据库操作Service实现
 * @createDate 2023-12-20 15:51:46
 */
@Service
public class UsersServiceImpl extends ServiceImpl<UsersMapper, Users>
        implements UsersService {

    @Override
    public Result login(Users users) {
        LambdaQueryWrapper<Users> wrapper = new LambdaQueryWrapper<>();
        if (users != null) {
            wrapper.eq(Users::getUsername, users.getUsername());
            Users user = this.baseMapper.selectOne(wrapper);
            if (user != null) {
                if (user.getPassword().equals(users.getPassword())) {
                    return Result.success("登录成功", user);
                } else {
                    return Result.error("登录失败");
                }
            }
        }
        return Result.error("登录失败");
    }
}





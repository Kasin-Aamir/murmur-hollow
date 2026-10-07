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
    public Users login(Users users) {

        if (users == null) {
            return null;
        }

        LambdaQueryWrapper<Users> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Users::getUsername, users.getUsername());

        Users user = this.getOne(wrapper);

        // 用户存在，且密码一致 → 返回用户对象
        if (user != null && user.getPassword().equals(users.getPassword())) {
            return user;
        }
        return null;

        /*LambdaQueryWrapper<Users> wrapper = new LambdaQueryWrapper<>();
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
        return Result.error("登录失败");*/
    }
}





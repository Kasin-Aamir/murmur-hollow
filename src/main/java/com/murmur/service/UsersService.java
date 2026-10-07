package com.murmur.service;

import com.murmur.entity.Users;
import com.baomidou.mybatisplus.extension.service.IService;
import com.murmur.util.Result;

/**
 * @author 辉
 * @description 针对表【users】的数据库操作Service
 * @createDate 2023-12-20 15:51:46
 */
public interface UsersService extends IService<Users> {

    Users login(Users users);
}

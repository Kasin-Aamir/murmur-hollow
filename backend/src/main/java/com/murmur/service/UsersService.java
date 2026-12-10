package com.murmur.service;

import com.murmur.entity.Users;
import com.baomidou.mybatisplus.extension.service.IService;
import com.murmur.util.Result;

/**
 */
public interface UsersService extends IService<Users> {

    Users login(Users users);
}

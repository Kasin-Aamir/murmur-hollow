package com.murmur.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.murmur.entity.Friend;
import com.murmur.service.FriendService;
import com.murmur.mapper.FriendMapper;
import org.springframework.stereotype.Service;

/**
* @author 辉
* @description 针对表【friend(好友关系表：存申请记录和好友关系)】的数据库操作Service实现
* @createDate 2026-10-07 08:49:44
*/
@Service
public class FriendServiceImpl extends ServiceImpl<FriendMapper, Friend>
    implements FriendService{

}





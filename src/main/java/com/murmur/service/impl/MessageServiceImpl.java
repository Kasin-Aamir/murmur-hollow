package com.murmur.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.murmur.entity.Message;
import com.murmur.service.MessageService;
import com.murmur.mapper.MessageMapper;
import org.springframework.stereotype.Service;

/**
* @author 辉
* @description 针对表【message(聊天消息表)】的数据库操作Service实现
* @createDate 2026-10-06 10:58:29
*/
@Service
public class MessageServiceImpl extends ServiceImpl<MessageMapper, Message>
    implements MessageService{

}





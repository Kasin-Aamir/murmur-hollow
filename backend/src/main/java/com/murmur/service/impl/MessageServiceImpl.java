package com.murmur.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.murmur.entity.Message;
import com.murmur.service.MessageService;
import com.murmur.mapper.MessageMapper;
import org.springframework.stereotype.Service;

/**
*/
@Service
public class MessageServiceImpl extends ServiceImpl<MessageMapper, Message>
    implements MessageService{

}


package com.murmur.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.murmur.entity.Userinfo;
import com.murmur.service.UserinfoService;
import com.murmur.mapper.UserinfoMapper;
import com.murmur.vo.QueryPageBean;
import org.springframework.stereotype.Service;

/**
 */
@Service
public class UserinfoServiceImpl extends ServiceImpl<UserinfoMapper, Userinfo>
        implements UserinfoService {

}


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
 * @author 辉
 * @description 针对表【userinfo】的数据库操作Service实现
 * @createDate 2023-12-20 15:51:46
 */
@Service
public class UserinfoServiceImpl extends ServiceImpl<UserinfoMapper, Userinfo>
        implements UserinfoService {


}





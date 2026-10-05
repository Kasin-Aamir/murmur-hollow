package com.murmur.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.murmur.entity.Huitie;
import com.murmur.entity.Tiezi;
import com.murmur.entity.Userinfo;
import com.murmur.mapper.HuitieMapper;
import com.murmur.service.TieziService;
import com.murmur.mapper.TieziMapper;
import com.murmur.vo.QueryPageBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author 辉
 * @description 针对表【tiezi】的数据库操作Service实现
 * @createDate 2023-12-20 15:51:46
 */
@Service
@Transactional

public class TieziServiceImpl extends ServiceImpl<TieziMapper, Tiezi>
        implements TieziService {

    @Override
    public PageInfo<Tiezi> findAll(QueryPageBean queryPageBean, Integer uid) {
//        PageHelper.startPage(queryPageBean.getCurrentPage(), queryPageBean.getPageSize());
        System.out.println(uid);
        PageHelper.startPage(queryPageBean.getCurrentPage(), queryPageBean.getPageSize());
        LambdaQueryWrapper<Tiezi> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(uid != null, Tiezi::getUserid, uid);
        wrapper.like(StringUtils.isNotBlank(queryPageBean.getTitle()), Tiezi::getTitle, queryPageBean.getTitle());

        List<Tiezi> list = this.baseMapper.findAll(wrapper);
        return new PageInfo<>(list);
    }

    @Override
    public Tiezi queryTieZi(Integer id) {
        return this.baseMapper.queryTieZi(id);
    }
}





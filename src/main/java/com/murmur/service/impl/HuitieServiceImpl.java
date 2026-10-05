package com.murmur.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.murmur.entity.Huitie;
import com.murmur.service.HuitieService;
import com.murmur.mapper.HuitieMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author 辉
 * @description 针对表【huitie】的数据库操作Service实现
 * @createDate 2023-12-20 15:51:45
 */
@Service
public class HuitieServiceImpl extends ServiceImpl<HuitieMapper, Huitie>
        implements HuitieService {

    @Override
    public List<Huitie> queryHuiTie(Integer id) {
        return this.baseMapper.queryHuiTie(id);
    }
}





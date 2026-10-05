package com.murmur.mapper;

import com.murmur.entity.Huitie;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.murmur.entity.Tiezi;

import java.util.List;

/**
 * @author 辉
 * @description 针对表【huitie】的数据库操作Mapper
 * @createDate 2023-12-20 15:51:45
 * @Entity com.murmur.entity.Huitie
 */
public interface HuitieMapper extends BaseMapper<Huitie> {

    List<Huitie> queryHuiTie(Integer id);
}





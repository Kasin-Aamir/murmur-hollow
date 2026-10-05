package com.murmur.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.murmur.entity.Tiezi;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author 辉
* @description 针对表【tiezi】的数据库操作Mapper
* @createDate 2023-12-20 15:51:46
* @Entity com.murmur.entity.Tiezi
*/
public interface TieziMapper extends BaseMapper<Tiezi> {

    List<Tiezi> findAll( @Param("ew") LambdaQueryWrapper<Tiezi> wrapper);

    Tiezi queryTieZi(Integer id);
}





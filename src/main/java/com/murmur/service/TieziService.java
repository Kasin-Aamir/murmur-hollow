package com.murmur.service;

import com.github.pagehelper.PageInfo;
import com.murmur.entity.Huitie;
import com.murmur.entity.Tiezi;
import com.baomidou.mybatisplus.extension.service.IService;
import com.murmur.vo.QueryPageBean;

import java.util.List;
import java.util.Map;

/**
 * @author 辉
 * @description 针对表【tiezi】的数据库操作Service
 * @createDate 2023-12-20 15:51:46
 */
public interface TieziService extends IService<Tiezi> {

    PageInfo<Tiezi> findAll(QueryPageBean queryPageBean, Integer uid);

    Tiezi queryTieZi(Integer id);

}

package com.murmur.service;

import com.murmur.entity.Huitie;
import com.baomidou.mybatisplus.extension.service.IService;
import com.murmur.entity.Tiezi;

import java.util.List;

/**
 * @author 辉
 * @description 针对表【huitie】的数据库操作Service
 * @createDate 2023-12-20 15:51:45
 */
public interface HuitieService extends IService<Huitie> {
    List<Huitie> queryHuiTie(Integer id);
}

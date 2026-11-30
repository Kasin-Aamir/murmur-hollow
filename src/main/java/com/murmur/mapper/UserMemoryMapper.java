package com.murmur.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.murmur.entity.UserMemories;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户记忆 Mapper 接口
 * 继承 BaseMapper 后，自动拥有增删改查方法，不需要写 XML
 */
@Mapper
public interface UserMemoryMapper extends BaseMapper<UserMemories> {
}
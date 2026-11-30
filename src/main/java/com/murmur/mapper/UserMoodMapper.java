package com.murmur.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.murmur.entity.UserMood;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 用户心情记录 Mapper
 */
@Mapper
public interface UserMoodMapper extends BaseMapper<UserMood> {

    /**
     * 🚀 全站心情分布（最近 30 天）
     */
    @Select("SELECT mood, COUNT(*) AS cnt " +
            "FROM user_moods " +
            "WHERE record_date >= DATE_SUB(CURDATE(), INTERVAL 30 DAY) " +
            "GROUP BY mood")
    List<Map<String, Object>> getMoodDist();
}
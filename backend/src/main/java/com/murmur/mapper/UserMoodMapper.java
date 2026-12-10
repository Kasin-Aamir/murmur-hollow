package com.murmur.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.murmur.entity.UserMood;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 */
@Mapper
public interface UserMoodMapper extends BaseMapper<UserMood> {

    /**
     */
    @Select("SELECT mood, COUNT(*) AS cnt " +
            "FROM user_moods " +
            "WHERE record_date >= DATE_SUB(CURDATE(), INTERVAL 30 DAY) " +
            "GROUP BY mood")
    List<Map<String, Object>> getMoodDist();
}
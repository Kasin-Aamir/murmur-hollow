package com.murmur.mapper;

import com.murmur.entity.Message;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 */
public interface MessageMapper extends BaseMapper<Message> {

    /**
     */
    @Select("SELECT DATE(create_time) AS date, " +
            "COUNT(DISTINCT from_user_id) AS active, " +
            "COUNT(*) AS msgs " +
            "FROM message " +
            "WHERE from_user_id != -1 " +
            "AND create_time >= DATE_SUB(CURDATE(), INTERVAL 30 DAY) " +
            "GROUP BY DATE(create_time) " +
            "ORDER BY date DESC")
    List<Map<String, Object>> getDailyStats();

    /**
     */
    @Select("SELECT from_user_id AS user_id, MAX(create_time) AS last_time " +
            "FROM message " +
            "WHERE from_user_id != -1 " +
            "GROUP BY from_user_id")
    List<Map<String, Object>> getLastActiveTimes();

}
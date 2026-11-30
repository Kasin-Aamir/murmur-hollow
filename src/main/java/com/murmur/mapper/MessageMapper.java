package com.murmur.mapper;

import com.murmur.entity.Message;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * @author 辉
 * @description 针对表【message(聊天消息表)】的数据库操作Mapper
 * @createDate 2026-10-06 10:58:29
 * @Entity com.murmur.entity.Message
 */
public interface MessageMapper extends BaseMapper<Message> {

    /**
     * 🚀 统计最近 30 天：每天活跃人数、消息数
     * 只算用户发的（from_user_id != -1，排除 AI 发的）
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
     * 🚀 每个用户最后发消息的时间
     */
    @Select("SELECT from_user_id AS user_id, MAX(create_time) AS last_time " +
            "FROM message " +
            "WHERE from_user_id != -1 " +
            "GROUP BY from_user_id")
    List<Map<String, Object>> getLastActiveTimes();



}
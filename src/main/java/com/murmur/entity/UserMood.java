package com.murmur.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 用户每日心情记录实体
 * 对应表：user_moods
 */
@Data
@TableName("user_moods")
public class UserMood {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 心情类型：happy/calm/sad/angry/tired */
    private String mood;

    /** 记录日期（年月日） */
    private LocalDate recordDate;

    /** 首次记录时间 */
    private LocalDateTime createTime;

    /** 最后修改时间 */
    private LocalDateTime updateTime;
}
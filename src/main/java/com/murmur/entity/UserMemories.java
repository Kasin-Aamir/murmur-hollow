package com.murmur.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 用户长期记忆实体类
 * 对应数据库表：UserMemories
 */
@Data
@TableName("user_memories") // 告诉 MyBatis-Plus 这个类对应哪张表
public class UserMemories {

    @TableId(type = IdType.AUTO) // 主键自增
    private Long id;

    private Long userId; // 用户ID

    private String memoryType; // 记忆类型：ai_name/user_name/event/fact

    private String memoryValue; // 记忆内容

    private Integer isCurrent; // 是否当前有效：1=当前，0=历史

    private Integer importance; // 重要程度：1=普通，2=重要，3=非常重要

    private LocalDateTime createTime; // 创建时间

    private LocalDateTime updateTime; // 更新时间
}
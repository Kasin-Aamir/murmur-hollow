package com.murmur.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

/**
 */
@Data
@TableName("user_memories")
public class UserMemories {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String memoryType;

    private String memoryValue;

    private Integer isCurrent;

    private Integer importance;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
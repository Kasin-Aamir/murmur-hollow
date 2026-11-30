package com.murmur.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 每日彩蛋
 */
@Data
@TableName("egg_words")
public class EggWords implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String content;

    private String type;

    private LocalDate scheduleDate;

    private Integer enabled;

    private LocalDateTime createTime;

    private static final long serialVersionUID = 1L;
}
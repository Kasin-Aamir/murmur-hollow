package com.murmur.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;
import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @TableName message
 */
@TableName(value = "message")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Message implements Serializable {
    @TableId(type = IdType.AUTO) // 声明这是主键，且是数据库自增（AUTO）
    private Long id;

    private Long fromUserId;

    private Long toUserId;

    private String content;

    private Date createTime;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
package com.murmur.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @TableName users
 */
@TableName(value = "users")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Users implements Serializable {

    @TableId(type = IdType.AUTO)
    private Integer id;


    private String username;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;


    private String email;

    private String nickname;

    private Integer type;

    // 🚀 新增：注册时间（数据库字段 register_time 自动映射）
    private LocalDateTime registerTime;

    // 注销
    private Integer deleted;

    // 冷静期 倒计时
    private java.time.LocalDateTime deleteTime;

    private Integer passwordSet;   // 1=有密码 0=无密码（邮箱自动注册）

    /**
     * 邀请码（仅用于注册时接收，不入库）
     */
    @TableField(exist = false)
    private String inviteCode;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
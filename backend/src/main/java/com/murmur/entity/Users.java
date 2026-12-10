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

    private LocalDateTime registerTime;

    private Integer deleted;

    private java.time.LocalDateTime deleteTime;

    private Integer passwordSet;   // 1=有密码 0=无密码（邮箱自动注册）

    /**
     */
    @TableField(exist = false)
    private String inviteCode;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
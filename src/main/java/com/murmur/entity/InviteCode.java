package com.murmur.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 邀请码
 */
@Data
@TableName("invite_codes")
public class InviteCode implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 邀请码 */
    private String code;

    /** 使用者ID，NULL=未使用 */
    private Long usedBy;

    private static final long serialVersionUID = 1L;
}
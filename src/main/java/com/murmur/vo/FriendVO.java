package com.murmur.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class FriendVO {
    private Long myId;         // 我的ID
    private String keyword;    // 搜索关键词
    private Long targetId;     // 目标用户ID（申请加好友用）
    private Long applyId;      // 申请记录ID（同意/拒绝用）
    private Integer status;    // 状态（1同意 2拒绝）
}

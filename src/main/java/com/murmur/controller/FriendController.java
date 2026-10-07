package com.murmur.controller;

import cn.dev33.satoken.session.SaSession;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.murmur.entity.Friend;
import com.murmur.entity.Users;
import com.murmur.service.FriendService;
import com.murmur.service.UsersService;
import com.murmur.util.Result;

import com.murmur.vo.FriendVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/friend")
@CrossOrigin
public class FriendController {
    @Autowired
    private FriendService friendService;

    @Autowired
    private UsersService usersService;

    /**
     * 1. 搜索用户（按用户名或昵称模糊搜索，排除自己）
     */
    @RequestMapping("/search")
    public Result searchUser(@RequestBody FriendVO vo) {
        Long myId = StpUtil.getLoginIdAsLong();
        LambdaQueryWrapper<Users> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w.like(Users::getUsername, vo.getKeyword()).or().like(Users::getNickname, vo.getKeyword()));
        wrapper.ne(Users::getId, myId);
        List<Users> list = usersService.list(wrapper);
        return Result.success("搜索成功", list);
    }

    /**
     * 2. 发送好友申请（双向查重）
     */
    @RequestMapping("/apply")
    public Result applyFriend(@RequestBody FriendVO vo) {
        Long myId = StpUtil.getLoginIdAsLong();
        // 不能加自己
        if (myId.equals(vo.getTargetId())) {
            return Result.error("不能添加自己为好友");
        }

        // 🚀 校验目标用户是否存在
        Users target = usersService.getById(vo.getTargetId());
        if (target == null) {
            return Result.error("对方不存在");
        }

        // 双向查重
        LambdaQueryWrapper<Friend> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w.eq(Friend::getFromUserId, myId)
                        .eq(Friend::getToUserId, vo.getTargetId()))
                .or(w -> w.eq(Friend::getFromUserId, vo.getTargetId())
                        .eq(Friend::getToUserId, myId));
        List<Friend> existing = friendService.list(wrapper);

        if (!existing.isEmpty()) {
            for (Friend f : existing) {
                if (f.getStatus() == 1) {
                    return Result.error("你们已经是好友了");
                }
                if (f.getStatus() == 0) {
                    return Result.error("申请已存在，请等待对方处理");
                }
                if (f.getStatus() == 2) {
                    return Result.error("对方已拒绝，无法重复申请");
                }
            }
        }

        Friend friend = new Friend();
        friend.setFromUserId(myId);
        friend.setToUserId(vo.getTargetId());
        friend.setStatus(0);
        friendService.save(friend);
        return Result.success("申请已发送");
    }

    /**
     * 3. 处理好友申请（同意/拒绝）
     */
    @RequestMapping("/handle")
    public Result handleApply(@RequestBody FriendVO vo) {
        Long myId = StpUtil.getLoginIdAsLong();

        Friend friend = friendService.getById(vo.getApplyId());
        if (friend == null) {
            return Result.error("申请不存在");
        }

        // 🚀 关键：只有申请接收人本人才能处理
        if (!friend.getToUserId().equals(myId)) {
            return Result.error("无权处理此申请");
        }

        friend.setStatus(vo.getStatus());
        friendService.updateById(friend);
        return Result.success(vo.getStatus() == 1 ? "已同意" : "已拒绝");
    }

    /**
     * 4. 获取我收到的申请列表
     */
    @RequestMapping("/applyList")
    public Result getApplyList(@RequestBody FriendVO vo) {
        long myId = StpUtil.getLoginIdAsLong();
        LambdaQueryWrapper<Friend> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Friend::getToUserId, myId).eq(Friend::getStatus, 0);
        List<Friend> list = friendService.list(wrapper);

        List<Map<String, Object>> result = new ArrayList<>();
        for (Friend f : list) {
            Map<String, Object> map = new HashMap<>();
            map.put("applyId", f.getId());

            Users user = usersService.getById(f.getFromUserId());
            if (user == null) {
                continue; // 跳过这条，继续处理下一条
            }
            map.put("username", user.getUsername());
            map.put("nickname", user.getNickname());
            result.add(map);
        }
        return Result.success("获取成功", result);

    }

    /**
     * 5. 获取我的好友列表（只查 status=1）
     */
    @RequestMapping("/list")
    public Result getFriendList(@RequestBody FriendVO vo) {
        // 🚀 强制用当前登录用户ID
        long myId = StpUtil.getLoginIdAsLong();
        LambdaQueryWrapper<Friend> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w.eq(Friend::getFromUserId, myId).or().eq(Friend::getToUserId, myId))
                .eq(Friend::getStatus, 1);
        List<Friend> friends = friendService.list(wrapper);

//        Set<Long> friendIds = new HashSet<>();
//        for (Friend f : friends) {
//            if (f.getFromUserId().equals(myId)) {
//                // 如果发送人是我，说明好友是接收人，取接收人的ID
//                friendIds.add(f.getToUserId());
//            } else {
//                // 否则，好友就是发送人，取发送人的ID
//                friendIds.add(f.getFromUserId());
//            }
//        }

        Set<Long> friendIds = friends.stream().map(f ->
                f.getFromUserId().equals(myId) ? f.getToUserId() : f.getFromUserId()
        ).collect(Collectors.toSet());

        // 🚀 核心修复：如果没好友，直接返回空列表，不要往下走
        if (friends.isEmpty()) {
            return Result.success("获取成功", new ArrayList<>());
        }

        List<Users> friendInfos = usersService.listByIds(friendIds);
        return Result.success("获取成功", friendInfos);
    }

}

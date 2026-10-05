package com.murmur.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.github.pagehelper.PageInfo;
import com.murmur.chat.ChatHandler;
import com.murmur.entity.Userinfo;
import com.murmur.entity.Users;
import com.murmur.service.UserinfoService;
import com.murmur.service.UsersService;
import com.murmur.util.Result;
import com.murmur.vo.QueryPageBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@RestController
@CrossOrigin
public class UsersController {
    @Autowired
    private UsersService usersService;
    @Autowired
    private UserinfoService userinfoService;

    @RequestMapping("/login")
    public Result login(@RequestBody Users users) {
        return usersService.login(users);
    }

    @RequestMapping("/userInfo")
    public Result userInfo(Integer id) {
        LambdaQueryWrapper<Userinfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Userinfo::getUserid, id);
        List<Userinfo> userinfos = userinfoService.list(wrapper);
        if (userinfos.size() > 0) {
            return Result.success("查询成功", userinfos.get(0));
        } else {
            return Result.error("失败");
        }
    }

    @RequestMapping("/userList")
    public Result userList() {
        return Result.success("成功", usersService.list());
    }

    // 👇 新增的接口：获取在线用户ID列表
    @RequestMapping("/onlineUsers")
    public Result getOnlineUsers() {
        // 调用刚才在 ChatHandler 里写的方法，拿到Set集合
        Set<String> onlineIds = ChatHandler.getOnlineUsers();

        // 转成 List 方便返回给前端
        List<String> resultList = new ArrayList<>(onlineIds);

        // 用你项目里现成的 Result 类包装一下返回
        return Result.success("查询成功", resultList);
    }


    @RequestMapping("/register")
    public Result register(@RequestBody Users users) {
        users.setType(0);
        boolean b = usersService.save(users);
        if (b) {
            return Result.success("注册成功");
        } else {
            return Result.error("注册失败");
        }
    }

}

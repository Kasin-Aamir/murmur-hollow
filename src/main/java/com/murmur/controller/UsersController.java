package com.murmur.controller;

import cn.dev33.satoken.stp.StpUtil;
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

import java.util.*;

@RestController
@CrossOrigin
public class UsersController {
    @Autowired
    private UsersService usersService;
    @Autowired
    private UserinfoService userinfoService;

    @RequestMapping("/login")
    public Result login(@RequestBody Users user) {

        Users u = usersService.login(user);
        if (u == null) {
            return Result.error("用户名或密码错误");
        }

        // 3. 🚀 登录成功：Sa-Token 签发 token
        StpUtil.login(u.getId());

        // 4. 组装返回数据
        Map<String, Object> data = new HashMap<>();
        data.put("token", StpUtil.getTokenValue());
        data.put("user", u);

        return Result.success("登录成功", data);

//        if (users != null) {
//            return usersService.login(users);
//        } else {
//            return Result.error("登录失败");
//        }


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

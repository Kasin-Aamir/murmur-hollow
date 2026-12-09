package com.murmur;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.murmur.entity.Userinfo;
import com.murmur.entity.Users;
import com.murmur.service.UserinfoService;
import com.murmur.service.UsersService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("dev")
class SpringBootBbsApplicationTests {

    @Autowired
    private UsersService usersService;
    @Autowired
    private UserinfoService userinfoService;

    @Test
    void contextLoads() {
    }

    @Test
    public void Test01() {
       
        for (Users users : usersService.list()) {
            System.out.println(users);
        }


    }
}

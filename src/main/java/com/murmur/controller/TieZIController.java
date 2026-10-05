package com.murmur.controller;

import com.github.pagehelper.PageInfo;
import com.murmur.entity.Huitie;
import com.murmur.entity.Tiezi;
import com.murmur.service.HuitieService;
import com.murmur.service.TieziService;
import com.murmur.util.Result;
import com.murmur.vo.QueryPageBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin
public class TieZIController {
    @Autowired
    private TieziService tieziService;
    @Autowired
    private HuitieService huitieService;

    @RequestMapping("/findAll")
    public Result findAll(@RequestBody QueryPageBean queryPageBean, Integer uid) {
//        System.out.println(queryPageBean);
        PageInfo<Tiezi> pageInfo = tieziService.findAll(queryPageBean, uid);
        return Result.success("成功", pageInfo);
    }

    @RequestMapping("addTiezi")
    public Result addTiezi(@RequestBody Tiezi tiezi) {
        try {
            SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
            String time = format.format(new Date());
            tiezi.setPublishtime(time);
            System.out.println(tiezi);
            boolean b = tieziService.save(tiezi);
            if (b) {
                return Result.success("发布成功");
            } else {
                return Result.error("发布失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("发布失败");
        }
    }

    @RequestMapping("/queryTieZi")
    public Result queryTieZi(Integer id) {
        try {
            Map<String, Object> map = new HashMap<>();
            Tiezi tiezi = tieziService.queryTieZi(id);
            List<Huitie> huitie = huitieService.queryHuiTie(id);
            map.put("tiezi", tiezi);
            map.put("huitie", huitie);
            return Result.success("成功", map);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("失败");
        }
    }

    @RequestMapping("fabiao")
    public Result fabiao(@RequestBody Huitie huitie) {
        try {
            huitie.setPublishtime(new Date().toString());
            System.out.println(huitie);

            boolean b = huitieService.save(huitie);
            System.out.println(b);
            if (b) {
                return Result.success("发表成功");
            } else {
                return Result.error("发表失败");
            }
        } catch (Exception e) {
            return Result.error("发表失败");
        }
    }
}

package com.murmur.controller;

import com.murmur.ai.RagService;
import com.murmur.entity.Tiezi;
import com.murmur.mapper.TieziMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * RAG 同步控制器
 * 手动触发树洞帖子同步到 LangChain 向量库
 */
@Slf4j
@RestController
@RequestMapping("/rag")
public class RagController {

    @Autowired
    private RagService ragService;

    @Autowired
    private TieziMapper tieziMapper;

    /**
     * 同步所有树洞帖子到 LangChain 向量库
     */
    @PostMapping("/sync")
    public Map<String, Object> syncAll() {
        LambdaQueryWrapper<Tiezi> wrapper = new LambdaQueryWrapper<>();
        List<Tiezi> posts = tieziMapper.findAll(wrapper);

        List<Map<String, Object>> postList = new ArrayList<>();
        for (Tiezi post : posts) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", post.getId());
            map.put("title", post.getTitle());
            map.put("content", post.getContent());
            map.put("author", post.getUsers() != null && post.getUsers().getUsername() != null
                    ? post.getUsers().getUsername() : "匿名");
            postList.add(map);
        }

        ragService.ingestPosts(postList);
        Map<String, Object> result = new HashMap<>();
        result.put("synced", postList.size());
        result.put("total", posts.size());
        return result;
    }

    /**
     * 同步单个帖子
     */
    @PostMapping("/sync/{id}")
    public Map<String, Object> syncOne(@PathVariable Long id) {
        Tiezi post = tieziMapper.queryTieZi(id.intValue());
        if (post == null) {
            Map<String, Object> result = new HashMap<>();
            result.put("error", "帖子不存在");
            return result;
        }

        Map<String, Object> map = new HashMap<>();
        map.put("id", post.getId());
        map.put("title", post.getTitle());
        map.put("content", post.getContent());
        map.put("author", post.getUsers() != null && post.getUsers().getUsername() != null
                ? post.getUsers().getUsername() : "匿名");

        ragService.ingestPosts(Collections.singletonList(map));
        Map<String, Object> result = new HashMap<>();
        result.put("synced", 1);
        return result;
    }

    /**
     * RAG 服务状态
     */
    @GetMapping("/status")
    public Map<String, Object> status() {
        Map<String, Object> result = new HashMap<>();
        result.put("service", "langchain-bbs");
        result.put("status", "running");
        return result;
    }
}

package com.murmur.ai;

import com.murmur.entity.Tiezi;
import com.murmur.mapper.TieziMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * RAG 定时同步服务
 * 每 10 分钟同步新增树洞帖子到 LangChain 向量库
 */
@Slf4j
@Service
public class RagSyncService {

    @Autowired
    private RagService ragService;

    @Autowired
    private TieziMapper tieziMapper;

    // 上次同步的最大 ID
    private volatile long lastSyncedId = 0;

    /**
     * 每 10 分钟同步一次新增帖子
     */
    @Scheduled(fixedDelay = 600_000)
    public void syncNewPosts() {
        try {
            LambdaQueryWrapper<Tiezi> wrapper = new LambdaQueryWrapper<>();
            wrapper.gt(lastSyncedId > 0, Tiezi::getId, lastSyncedId)
                    .orderByAsc(Tiezi::getId);

            List<Tiezi> posts = tieziMapper.findAll(wrapper);
            if (posts.isEmpty()) {
                return;
            }

            List<Map<String, Object>> postList = new ArrayList<>();
            long maxId = lastSyncedId;
            for (Tiezi post : posts) {
                Map<String, Object> map = new HashMap<>();
                map.put("id", post.getId());
                map.put("title", post.getTitle());
                map.put("content", post.getContent());
                map.put("author", post.getUsers() != null && post.getUsers().getUsername() != null
                        ? post.getUsers().getUsername() : "匿名");
                postList.add(map);
                if (post.getId() > maxId) {
                    maxId = post.getId();
                }
            }

            ragService.ingestPosts(postList);
            lastSyncedId = maxId;
            log.info("RAG 定时同步完成: {} 条帖子, lastId={}", postList.size(), lastSyncedId);
        } catch (Exception e) {
            log.warn("RAG 定时同步失败: {}", e.getMessage());
        }
    }
}

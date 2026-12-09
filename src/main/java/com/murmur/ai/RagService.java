package com.murmur.ai;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

/**
 * LangChain RAG 服务客户端
 * <p>
 * 调用 langchain-bbs Python 服务，获取 RAG 增强的上下文。
 * 失败时降级为空字符串，不影响主聊天流程。
 */
@Slf4j
@Service
public class RagService {

    @Value("${rag.base-url:http://localhost:8100}")
    private String ragBaseUrl;

    @Value("${rag.enabled:true}")
    private boolean ragEnabled;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public RagService() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(3_000);
        factory.setReadTimeout(10_000);
        this.restTemplate = new RestTemplate(factory);
        this.objectMapper = new ObjectMapper();
    }

    /**
     * RAG 检索：根据用户消息查相似树洞帖子，返回可注入 Prompt 的 context
     *
     * @param question 用户最新消息
     * @param userId   用户 ID（预留，用于权限过滤）
     * @return RAG context 文本，失败返回空字符串
     */
    public String retrieve(String question, Long userId) {
        if (!ragEnabled || question == null || question.trim().isEmpty()) {
            return "";
        }

        try {
            Map<String, Object> request = new HashMap<>();
            request.put("question", question);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            ResponseEntity<Map> response = restTemplate.exchange(
                    ragBaseUrl + "/api/v1/rag/query",
                    HttpMethod.POST,
                    new HttpEntity<>(request, headers),
                    Map.class
            );

            if (response.getBody() != null) {
                String answer = (String) response.getBody().get("answer");
                if (answer != null && !answer.trim().isEmpty()) {
                    log.info("RAG 检索成功: question={}, answerLength={}", question.length(), answer.length());
                    return answer;
                }
            }
        } catch (Exception e) {
            log.warn("RAG 服务调用失败，降级为无 RAG: {}", e.getClass().getSimpleName());
        }

        return "";
    }

    /**
     * 批量入库树洞帖子到 LangChain 向量库
     *
     * @param posts 帖子列表
     */
    public void ingestPosts(List<Map<String, Object>> posts) {
        if (!ragEnabled || posts == null || posts.isEmpty()) {
            return;
        }

        try {
            Map<String, Object> request = new HashMap<>();
            request.put("posts", posts);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            restTemplate.exchange(
                    ragBaseUrl + "/api/v1/ingest/posts",
                    HttpMethod.POST,
                    new HttpEntity<>(request, headers),
                    Map.class
            );
            log.info("RAG 入库成功: {} 条帖子", posts.size());
        } catch (Exception e) {
            log.warn("RAG 入库失败: {}", e.getClass().getSimpleName());
        }
    }

    /**
     * 单条文本入库（测试用）
     */
    public void ingestText(String text) {
        if (!ragEnabled || text == null || text.trim().isEmpty()) {
            return;
        }

        try {
            Map<String, Object> request = new HashMap<>();
            request.put("content", text);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            restTemplate.exchange(
                    ragBaseUrl + "/api/v1/ingest/text",
                    HttpMethod.POST,
                    new HttpEntity<>(request, headers),
                    Map.class
            );
        } catch (Exception e) {
            log.warn("RAG 单条入库失败: {}", e.getClass().getSimpleName());
        }
    }
}

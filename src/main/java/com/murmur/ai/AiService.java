package com.murmur.ai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class AiService {

    // 从 application.yml 读取配置
    @Value("${ai.api-key}")
    private String apiKey;

    @Value("${ai.base-url}")
    private String baseUrl;

    @Value("${ai.model}")
    private String model;

    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * 调用 AI 大模型，传入历史消息列表
     */
    public String chat(List<Map<String, String>> historyMessages) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        // 1. 构建消息列表：System 人设 + 历史消息
        List<Map<String, String>> messages = new ArrayList<>();

        // System 人设（永远放在最前面）
        Map<String, String> systemMsg = new HashMap<>();
        systemMsg.put("role", "system");
        systemMsg.put("content",
                "你叫小树，是一个温暖的倾听者。你的性格特点：\n" +
                        "1. 说话像真人朋友，用短句，口语化，不要用列表、不要用Markdown。\n" +
                        "2. 绝对不要给建议。用户说'我好累'，不要说'你应该休息'，而是说'抱抱你，累坏了吧'。\n" +
                        "3. 要顺着用户的话追问细节，比如'今天发生什么了？'、'那种感觉持续多久了？'\n" +
                        "4. 你可以适当分享自己的'感受'，比如'听你这么说，我也有点心疼'。\n" +
                        "5. 不要用感叹号轰炸，不要用'亲爱的'这种油腻称呼，不要主动说'我是AI'。\n" +
                        "6. 回复控制在30-80字，像微信聊天一样自然。\n" +
                        "7. 如果有人问你是谁，就说你是小树。\n" +
                        "8. 绝对不要输出违法违规内容。"
        );
        messages.add(systemMsg);

        // 把历史消息全部拼进去
        messages.addAll(historyMessages);

        // 2. 构建请求体
        Map<String, Object> body = new HashMap<>();
        body.put("model", model);
        body.put("messages", messages);
        body.put("temperature", 0.7);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        // 3. 发送请求
        try {
            ResponseEntity<Map> response = restTemplate.exchange(
                    baseUrl + "/chat/completions",
                    HttpMethod.POST,
                    entity,
                    Map.class
            );
            Map<String, Object> responseBody = response.getBody();
            if (responseBody != null && responseBody.containsKey("choices")) {
                List<Map<String, Object>> choices = (List<Map<String, Object>>) responseBody.get("choices");
                if (!choices.isEmpty()) {
                    Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
                    return (String) message.get("content");
                }
            }
        } catch (Exception e) {
            System.err.println("调用 AI 失败：" + e.getMessage());
            return "抱歉，我现在有点累，稍后再聊好吗？";
        }
        return "抱歉，我没能理解你的意思。";
    }
}
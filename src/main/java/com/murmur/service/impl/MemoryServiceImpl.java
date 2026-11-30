package com.murmur.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.murmur.ai.AiService;
import com.murmur.entity.UserMemories;
import com.murmur.mapper.UserMemoryMapper;
import com.murmur.service.MemoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 用户记忆服务实现类
 */
@Slf4j
@Service
public class MemoryServiceImpl implements MemoryService {

    @Autowired
    private UserMemoryMapper memoryMapper;

    // 🚀 用 @Lazy 打破 AiService 和 MemoryService 的循环依赖
    @Lazy
    @Autowired
    private AiService aiService;

    // JSON 解析工具
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 提取并保存记忆
     */
    @Override
    @Transactional
    public void extractAndSave(Long userId, String userMessage) {
        try {
            // 1. 构造提取记忆的 Prompt
            String prompt = "请从用户的话中提取AI名字、用户名字、重要事实。\n" +
                    "【重要规则】\n" +
                    "1. 如果用户的话里没有明确的信息，对应字段请直接省略，不要编造。\n" +
                    "2. 不要输出'未知'、'具体内容未知'、'未提及'这类占位符。\n" +
                    "3. 只提取用户【明确表达】的事实，不要推测。\n" +
                    "4. 只返回纯 JSON，不要任何解释，不要用 ``` 包裹，不要在 JSON 前后加任何文字。\n" +
                    "格式：{\"ai_name\":\"名字\", \"user_name\":\"名字\", \"fact\":\"事实\"}\n" +
                    "用户说：\"" + userMessage + "\"";

            // 2. 调用 AI 提取
            String jsonResp = aiService.callExtractApi(prompt);

            // 如果 AI 没提取出有效内容，直接返回
            if (jsonResp == null || jsonResp.trim().isEmpty() || jsonResp.trim().equals("{}")) {
                return;
            }

            // 3. 解析 AI 返回的 JSON（先清理 markdown 包裹 + 提取纯 JSON）
            JsonNode root = parseAiJson(jsonResp);
            if (root == null) {
                log.info("AI 返回内容无法解析为 JSON，跳过记忆提取");
                return;
            }

            // 4. 处理 AI 名字（如果有）
            if (root.has("ai_name") && !root.get("ai_name").asText().isEmpty()) {
                String aiName = root.get("ai_name").asText();

                // 把旧的名字标记为"历史"
                memoryMapper.update(null, new LambdaUpdateWrapper<UserMemories>()
                        .eq(UserMemories::getUserId, userId)
                        .eq(UserMemories::getMemoryType, "ai_name")
                        .eq(UserMemories::getIsCurrent, 1)
                        .set(UserMemories::getIsCurrent, 0));

                // 插入新的名字
                UserMemories m = new UserMemories();
                m.setUserId(userId);
                m.setMemoryType("ai_name");
                m.setMemoryValue(aiName);
                m.setImportance(3);
                memoryMapper.insert(m);
                log.info("记忆更新：AI名字 -> {}", aiName);
            }

            // 5. 处理用户名字（如果有）
            if (root.has("user_name") && !root.get("user_name").asText().isEmpty()) {
                String userName = root.get("user_name").asText();

                // 把旧的名字标记为"历史"
                memoryMapper.update(null, new LambdaUpdateWrapper<UserMemories>()
                        .eq(UserMemories::getUserId, userId)
                        .eq(UserMemories::getMemoryType, "user_name")
                        .eq(UserMemories::getIsCurrent, 1)
                        .set(UserMemories::getIsCurrent, 0));

                UserMemories m = new UserMemories();
                m.setUserId(userId);
                m.setMemoryType("user_name");
                m.setMemoryValue(userName);
                m.setImportance(3);
                memoryMapper.insert(m);
                log.info("记忆更新：用户名字 -> {}", userName);
            }

            // 6. 处理事实/事件
            if (root.has("fact") && !root.get("fact").asText().isEmpty()) {
                String fact = root.get("fact").asText();

                // 过滤垃圾内容
                if (fact.contains("未知") || fact.contains("未提及")
                        || fact.contains("具体内容") || fact.length() < 3) {
                    log.info("过滤无效记忆: {}", fact);
                } else {
                    UserMemories m = new UserMemories();
                    m.setUserId(userId);
                    m.setMemoryType("fact");
                    m.setMemoryValue(fact);
                    m.setImportance(2);
                    memoryMapper.insert(m);
                    log.info("记忆新增：事实 -> {}", fact);
                }
            }

        } catch (Exception e) {
            // 记忆提取是附加功能，失败了绝不能让主聊天流程崩溃
            log.warn("记忆提取失败: {}", e.getMessage());
        }
    }

    /**
     * 获取拼装好的记忆 Prompt
     */
    @Override
    public String getMemoryPrompt(Long userId) {
        // 1. 查当前有效的记忆（名字）
        List<UserMemories> currentList = memoryMapper.selectList(new LambdaQueryWrapper<UserMemories>()
                .eq(UserMemories::getUserId, userId)
                .eq(UserMemories::getIsCurrent, 1)
                .orderByDesc(UserMemories::getImportance));

        // 2. 查历史名字（最多 6 条）
        List<UserMemories> historyList = memoryMapper.selectList(new LambdaQueryWrapper<UserMemories>()
                .eq(UserMemories::getUserId, userId)
                .in(UserMemories::getMemoryType, "ai_name", "user_name")
                .eq(UserMemories::getIsCurrent, 0)
                .orderByDesc(UserMemories::getUpdateTime)
                .last("LIMIT 6"));

        // 3. 查最近事实（最多 10 条）
        List<UserMemories> factList = memoryMapper.selectList(new LambdaQueryWrapper<UserMemories>()
                .eq(UserMemories::getUserId, userId)
                .eq(UserMemories::getMemoryType, "fact")
                .orderByDesc(UserMemories::getCreateTime)
                .last("LIMIT 10"));

        // 4. 拼接 Prompt
        StringBuilder sb = new StringBuilder();

        for (UserMemories m : currentList) {
            if ("ai_name".equals(m.getMemoryType())) {
                sb.append("你现在叫【").append(m.getMemoryValue()).append("】。\n");
            }
            if ("user_name".equals(m.getMemoryType())) {
                sb.append("用户叫【").append(m.getMemoryValue()).append("】。\n");
            }
        }

        if (!historyList.isEmpty()) {
            sb.append("你以前叫过或者用户以前叫过：");
            for (UserMemories m : historyList) {
                sb.append("【").append(m.getMemoryValue()).append("】 ");
            }
            sb.append("。如果用户问起以前的名字，可以回忆。\n");
        }

        if (!factList.isEmpty()) {
            sb.append("你记得这些关于用户的事情：\n");
            for (UserMemories m : factList) {
                sb.append("- ").append(m.getMemoryValue()).append("\n");
            }
        }

        return sb.toString();
    }

    /**
     * 解析 AI 返回的 JSON
     *
     * AI 有时会：
     *   1. 用 ```json ... ``` 包裹
     *   2. 在 JSON 后面附一段警告文字（比如涉及自杀意念时）
     * 这里做清理，只提取第一个完整的 JSON 对象
     */
    private JsonNode parseAiJson(String raw) {
        if (raw == null || raw.isEmpty()) {
            return null;
        }
        String s = raw.trim();

        // 剥掉 markdown 代码块包裹
        if (s.startsWith("```")) {
            s = s.replaceFirst("^```(?:json)?\\s*", "");
            int end = s.lastIndexOf("```");
            if (end >= 0) {
                s = s.substring(0, end);
            }
        }
        s = s.trim();

        // 只提取第一个 { ... } 之间的内容
        int start = s.indexOf('{');
        int end = s.lastIndexOf('}');
        if (start < 0 || end < 0 || end <= start) {
            return null;
        }
        s = s.substring(start, end + 1);

        try {
            return objectMapper.readTree(s);
        } catch (Exception e) {
            log.warn("解析 AI JSON 失败: {}", e.getMessage());
            return null;
        }
    }
}
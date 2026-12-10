package com.murmur.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * 敏感词过滤器
 * 用 DFA（确定有穷自动机）实现，几万个词也不会慢
 */
@Slf4j
@Component
public class SensitiveWordUtil {

    /** Trie 树根节点 */
    private static final Node ROOT = new Node();

    /** Trie 节点 */
    private static class Node {
        Map<Character, Node> children = new HashMap<>();
        boolean isEnd = false;
    }

    /**
     * Spring 启动时自动调用，加载词库
     */
    @PostConstruct
    public void init() {
        try {
            ClassPathResource resource = new ClassPathResource("sensitive-words.txt");
            if (!resource.exists()) {
                log.warn("敏感词库文件不存在，跳过加载");
                return;
            }
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8));
            String line;
            int count = 0;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                addWord(line);
                count++;
            }
            reader.close();
            log.info("敏感词库加载完成，共 {} 个词", count);
        } catch (Exception e) {
            log.error("敏感词库加载失败", e);
        }
    }

    /**
     * 往 Trie 里加一个词
     */
    private void addWord(String word) {
        Node node = ROOT;
        for (int i = 0; i < word.length(); i++) {
            char c = word.charAt(i);
            node = node.children.computeIfAbsent(c, k -> new Node());
        }
        node.isEnd = true;
    }

    /**
     * 检查是否包含敏感词
     */
    public static boolean contains(String text) {
        return findFirst(text) != null;
    }

    /**
     * 返回第一个命中的敏感词，没有返回 null
     */
    public static String findFirst(String text) {
        if (text == null || text.isEmpty()) {
            return null;
        }
        for (int i = 0; i < text.length(); i++) {
            Node node = ROOT;
            for (int j = i; j < text.length(); j++) {
                Node next = node.children.get(text.charAt(j));
                if (next == null) {
                    break;
                }
                node = next;
                if (node.isEnd) {
                    return text.substring(i, j + 1);
                }
            }
        }
        return null;
    }

    /**
     * 把敏感词替换成 *
     */
    public static String replace(String text, char replaceChar) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        StringBuilder sb = new StringBuilder(text);
        for (int i = 0; i < text.length(); i++) {
            Node node = ROOT;
            int end = -1;
            for (int j = i; j < text.length(); j++) {
                Node next = node.children.get(text.charAt(j));
                if (next == null) {
                    break;
                }
                node = next;
                if (node.isEnd) {
                    end = j;
                }
            }
            if (end != -1) {
                for (int k = i; k <= end; k++) {
                    sb.setCharAt(k, replaceChar);
                }
                i = end;
            }
        }
        return sb.toString();
    }
}
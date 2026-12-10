# 架构说明

## 1. 分层总览

```
浏览器 (Vue 3)
   │  HTTP / WebSocket
   ▼
Nginx :80 ── 静态文件 + 反代
   │
   ▼
Spring Boot :8080
   ├─ controller/   REST 接口，参数校验、鉴权、返回包装
   ├─ chat/         WebSocket 长连接、消息调度
   ├─ service/      业务逻辑（用户、心情、反馈、统计、记忆）
   ├─ ai/           大模型调用、Prompt 组装、RAG 客户端
   ├─ mapper/       MyBatis-Plus 数据访问
   └─ util/         限流、敏感词、密码、IP
   │
   ├──────────────► MySQL 8   业务数据、消息、记忆
   ├──────────────► Redis 7   每日 Token 限额、在线状态、Sa-Token 会话
   └──────────────► AI Service（OpenAI 兼容）
                       │
                       └──► RAG Service :8100（可选，Python）
```

设计原则：**AI 是可降级的旁路**。RAG 挂掉、AI 超时，聊天流程仍然要能走完（落库、提示重试），不能把用户消息丢掉。

## 2. 聊天主链路

```
前端发送 ──► /chat?token=xxx (WebSocket)
                 │
                 ├─ 校验：登录态、消息长度、2 秒内单条限制
                 ├─ 敏感词过滤（命中即拦截，不进 AI）
                 ├─ 落库（message 表，to_user_id = -1 表示 AI 会话）
                 │
                 ├─ 800ms debounce：窗口内的多条消息合并成一次 AI 调用
                 │
                 ├─ 异步线程池调 AI（不阻塞 handleTextMessage）
                 │    ├─ 拼 System Prompt：人格 + 格式约束 + 记忆 + RAG 上下文
                 │    ├─ 危机关键词命中 → 切旗舰模型
                 │    └─ 每日 Token 限额检查（超限直接返回提示）
                 │
                 ├─ 解析 `|||` 分条 → 按节奏逐条推送（打字动画）
                 └─ 落库 AI 回复 + 异步触发记忆提取
```

几个刻意的取舍：

- **debounce 800ms**：用户连着发三句短话，合并成一轮回复，避免 AI 被拆成三次追问。
- **分条推送**：模型被要求用 `|||` 分隔 1~3 条短句，服务端按条推送，前端做出「对方正在打字」的节奏感。
- **主动问候**：用户最后一条消息后 180~300 秒内无新消息，触发一轮关心；第二轮更轻，不追问。
- **线程池分离**：AI 调用、记忆提取、分片推送、debounce、主动问候各自独立，互不抢线程。

## 3. 记忆链路

```
用户消息 ──► MemoryService.extract()
                 │
                 ├─ 调 AI 提取结构化事实（JSON）
                 │    memory_type: ai_name / user_name / event / fact
                 │    memory_value: "昵称"、"感冒了"
                 │    importance: 1 普通 / 2 重要 / 3 非常重要
                 │
                 ├─ 与已有记忆比对：同类型同值则跳过，冲突则旧记录 is_current = 0
                 └─ 写入 user_memories
                 │
下一次对话 ──► MemoryService.buildPrompt()
                 └─ 取 is_current = 1 的记忆，按重要度排序拼进 System Prompt
```

记忆是**按用户隔离**的，只在本人的对话里注入，不跨用户。

## 4. RAG 检索链路

```
知识文档（静态）
   │  POST /api/v1/ingest/docs
   ▼
rag/main.py ── 分块 ──► BGE Embedding（本地 ONNX）──► ChromaDB
   │
用户提问 ──► AiService ──► POST /api/v1/rag/query
                              │
                              ├─ 向量召回 top-k
                              ├─ 拼成上下文
                              └─ 返回文本
   │
   ▼
注入 System Prompt 的「参考·心理健康知识」段落
```

关键点：

- **可选**：`RAG_ENABLED=false` 时完全不调用，AI 正常对话。
- **降级**：请求超时或服务异常，返回空上下文，不阻塞主流程。
- **零 API 费用**：Embedding 用本地 BGE 模型，只有生成走外部 API。
- **内容审核**：`/api/v1/moderate` 提供 LLM 审核通道，可作为敏感词过滤的补充。

## 5. 存储模型

| 存储 | 内容 | 说明 |
|---|---|---|
| MySQL `users` | 账号 | 密码 BCrypt，软删除 |
| MySQL `userinfo` | 生日 | 与 users 一对一 |
| MySQL `message` | 聊天记录 | `to_user_id = -1` 表示 AI 会话 |
| MySQL `user_memories` | 长期记忆 | `is_current` 标记当前有效 |
| MySQL `user_moods` | 心情 | 用户 + 日期唯一 |
| MySQL `feedback` | 反馈 | 已读状态 |
| MySQL `invite_codes` | 邀请码 | 可选开启 |
| MySQL `egg_words` | 彩蛋 | 按日期投放 |
| Redis | 每日 Token 计数、在线用户、Sa-Token 会话 | 无持久化要求 |

## 6. 部署形态

- **单机 Docker Compose**：MySQL + Redis + 后端 + 前端 Nginx，一个 `docker compose up` 起全套。
- **传统部署**：systemd 跑 jar，Nginx 托管前端静态文件并反代 `/api` 与 `/chat`。
- **RAG 分离**：RAG 可以单独跑在另一台机器（比如有显卡的本机），通过内网或隧道访问。

## 7. 扩展点

| 想做的事 | 改哪里 |
|---|---|
| 换 AI 供应商 | 只改 `AI_BASE_URL` / `AI_MODEL`，代码不用动 |
| 换人设 | `AiService.buildSystemMsg()` 里的 Prompt 段落 |
| 加敏感词 | `backend/src/main/resources/sensitive-words.txt`，一行一个 |
| 加心情类型 | 前端 `Chat.vue` 的 mood 列表 + 后端字段枚举 |
| 换 Embedding 模型 | `rag/.env` 的 `EMBEDDING_PROVIDER` 与模型路径 |
| 加新渠道（如桌面端） | 复用 REST + WebSocket，不需要改 AI 层 |

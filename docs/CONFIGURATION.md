# 配置说明

后端配置分三层，优先级从高到低：

1. 环境变量（推荐，生产用）
2. `backend/src/main/resources/application.yml`（本地开发，已被 `.gitignore` 忽略）
3. `application-prod.yml` / `application-dev.yml` 里的默认值

配置模板：`backend/src/main/resources/application.yml.example`。

## 数据库

| 变量 | 默认值 | 说明 |
|---|---|---|
| `DB_URL` | `jdbc:mysql://127.0.0.1:3306/murmur?...` | JDBC 连接串 |
| `DB_USER` | `murmur` | 数据库账号 |
| `DB_PASSWORD` | 空 | 数据库密码 |

## Redis

| 变量 | 默认值 | 说明 |
|---|---|---|
| `REDIS_HOST` | `127.0.0.1` | 地址 |
| `REDIS_PORT` | `6379` | 端口 |
| `REDIS_PASSWORD` | 空 | 密码，无密码留空 |

Redis 用于：每日 Token 限额、在线用户、Sa-Token 会话、邮箱验证码。

## AI 接口

| 变量 | 默认值 | 说明 |
|---|---|---|
| `AI_API_KEY` | 空 | API Key |
| `AI_BASE_URL` | 空 | OpenAI 兼容地址，**以 `/v1` 结尾** |
| `AI_MODEL` | 空 | 轻量模型，日常对话 |
| `AI_MODEL_STRONG` | 空 | 旗舰模型，危机场景切换 |

任何 OpenAI 兼容服务都能用：DeepSeek、通义千问、自建中转、本地 vLLM。

## 邮件

| 变量 | 默认值 | 说明 |
|---|---|---|
| `MAIL_HOST` | `smtp.qq.com` | SMTP 服务器 |
| `MAIL_PORT` | `587` | 端口，需 STARTTLS |
| `MAIL_USERNAME` | 空 | 发件邮箱 |
| `MAIL_PASSWORD` | 空 | **SMTP 授权码**，不是登录密码 |

## RAG

| 变量 | 默认值 | 说明 |
|---|---|---|
| `RAG_ENABLED` | `false` | 是否启用检索增强 |
| `RAG_BASE_URL` | `http://127.0.0.1:8100` | RAG 服务地址 |

RAG 服务自身配置在 `rag/.env`，见 [`rag/.env.example`](../rag/.env.example)：

| 变量 | 说明 |
|---|---|
| `LLM_API_KEY` / `LLM_BASE_URL` / `LLM_MODEL` | 生成模型（OpenAI 兼容） |
| `EMBEDDING_PROVIDER` | `local`（默认，本地 BGE）或 `api` |
| `LOCAL_EMBEDDING_MODEL_PATH` | 本地模型路径 |
| `CHROMA_PERSIST_DIR` | 向量库目录 |
| `TOP_K` / `CHUNK_SIZE` / `CHUNK_OVERLAP` | 检索与切块参数 |
| `PORT` | 服务端口，默认 8100 |

## 其他

| 变量 | 默认值 | 说明 |
|---|---|---|
| `CORS_ORIGINS` | `*` | 允许的跨域来源，逗号分隔；生产务必收紧 |
| `INVITE_REQUIRED` | `false` | 是否开启邀请码注册 |
| `LOG_FILE` | `/var/log/murmur/app.log` | 日志路径 |

## 必须覆盖的项

生产环境至少要覆盖这四个，否则等于裸奔：

```
DB_PASSWORD
REDIS_PASSWORD
AI_API_KEY
CORS_ORIGINS
```

docker compose 里的 `MYSQL_ROOT_PASSWORD` / `DB_PASSWORD` 默认值只用于本地体验。

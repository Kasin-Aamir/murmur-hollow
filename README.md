# murmur

AI 树洞 —— 一个温柔倾听的匿名倾诉社区。

用户可以发帖倾诉、与 AI 角色「Ling」一对一聊天、管理每日心情记录，也可以和朋友互加好友。

## 架构

```
                    ┌─────────────┐
                    │   浏览器     │
                    │  (Vue 3)    │
                    └──────┬──────┘
                           │ HTTP / WebSocket
                    ┌──────▼──────┐
                    │  Nginx :80  │ ← 静态文件 + 反向代理
                    └──────┬──────┘
                           │
              ┌────────────▼────────────┐
              │   Spring Boot :8080     │
              │  (REST + WebSocket)     │
              └──┬──────┬──────┬────────┘
                 │      │      │
         ┌───────▼┐  ┌──▼───┐  ┌▼──────────┐
         │ MySQL  │  │Redis │  │ AI Service │
         │  :3306 │  │:6379 │  │ (OpenAI 兼 │
         └────────┘  └──────┘  │  容接口)   │
                               └────┬───────┘
                                    │ HTTP
                           ┌────────▼────────┐
                           │ RAG Service     │
                           │ (Python :8100)  │
                           │ LangChain +     │
                           │ ChromaDB        │
                           └─────────────────┘
```

## 技术栈

- **后端**: Spring Boot 3.2 + MyBatis-Plus + MySQL + Redis + Sa-Token
- **前端**: Vue 3 + Vite + Element Plus + Pinia
- **AI**: OpenAI 兼容接口（支持 DeepSeek / 通义千问 / 自定义中转）
- **RAG**: LangChain + ChromaDB + 本地 BGE Embedding（可选）

## 功能

- 匿名发帖 / 回帖
- AI 树洞（Ling）：记忆、危机检测、主动问候、分条回复
- 用户系统：邮箱验证码登录 / 密码登录
- 好友系统：申请 / 同意 / 拒绝
- 心情记录：每日心情打卡
- 管理后台：全站统计
- 反馈系统

## 快速启动

### 前置条件

- JDK 17+
- MySQL 8+
- Redis
- Docker（可选，用 docker-compose 一键起）

### 方式一：Docker Compose（推荐）

```bash
# 1. 配置环境变量
export AI_API_KEY=your-key
export AI_BASE_URL=https://your-ai-endpoint/v1
export AI_MODEL=your-model

# 2. 启动全套（MySQL + Redis + 后端 + 前端）
docker compose --profile full up -d --build

# 3. 查看状态
docker compose ps
```

访问 `http://localhost` 即可。RAG 服务默认关闭，需要时：

```bash
# 先配置 RAG 的 .env
cd rag && cp .env.example .env && 编辑后回到上级

# 带 RAG 启动
docker compose --profile rag up -d --build
```

### 方式二：本地开发

#### 1. 建库

```sql
CREATE DATABASE murmur DEFAULT CHARSET utf8mb4;
SOURCE sql/schema.sql;
```

#### 2. 后端配置

复制 `src/main/resources/application.yml.example` 为 `application.yml`，填入你的数据库和 AI 配置：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/murmur?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai
    username: your_user
    password: your_password

ai:
  api-key: your-api-key
  base-url: https://your-ai-endpoint/v1
  model: your-model-name
```

或通过环境变量注入：

```bash
export DB_URL="jdbc:mysql://localhost:3306/murmur"
export DB_USER="your_user"
export DB_PASSWORD="your_password"
export AI_API_KEY="your-api-key"
export AI_BASE_URL="https://your-ai-endpoint/v1"
export AI_MODEL="your-model-name"
```

#### 3. 启动后端

```bash
mvn spring-boot:run
# 默认端口 8080
```

#### 4. 启动前端

```bash
cd murmur-web
npm install
npm run dev
# 默认端口 5173
```

#### 5. 启动 RAG（可选）

```bash
cd rag
pip install -r requirements.txt
cp .env.example .env   # 填入 LLM API key
python main.py          # 端口 8100
```

## API 接口

主要接口：

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/login` | 密码登录 |
| POST | `/register` | 注册 |
| POST | `/auth/email/send` | 发送邮箱验证码 |
| POST | `/auth/email/login` | 邮箱验证码登录 |
| GET | `/message/history` | 聊天记录 |
| GET | `/onlineUsers` | 在线用户 |
| POST | `/friend/apply` | 好友申请 |
| POST | `/friend/accept/{id}` | 同意好友 |
| POST | `/friend/reject/{id}` | 拒绝好友 |
| GET | `/mood/list` | 心情记录列表 |
| POST | `/mood/save` | 保存心情 |
| GET | `/stats/overview` | 个人统计 |
| GET | `/admin/stats` | 全站统计（管理员） |
| POST | `/feedback` | 提交反馈 |
| WS | `/ws/chat` | WebSocket 聊天 |

## 部署指南

### 生产环境要求

- 服务器：1 核 1G+（推荐 2 核 2G）
- MySQL 8+ / Redis 7+
- JDK 17

### 后端部署

```bash
# 1. 构建
mvn package -DskipTests

# 2. 运行
java -jar target/murmur-0.0.1-SNAPSHOT.jar \
  --spring.profiles.active=prod \
  DB_URL=jdbc:mysql://127.0.0.1:3306/murmur \
  DB_USER=murmur \
  DB_PASSWORD=your-password \
  REDIS_HOST=127.0.0.1 \
  AI_API_KEY=your-key \
  AI_BASE_URL=https://your-ai-endpoint/v1 \
  AI_MODEL=your-model
```

或用 systemd：

```ini
# /etc/systemd/system/murmur.service
[Unit]
Description=Murmur Backend
After=network.target mysql.service redis.service

[Service]
Type=simple
User=murmur
WorkingDirectory=/opt/murmur
EnvironmentFile=/etc/murmur/murmur.env
ExecStart=/usr/bin/java -jar /opt/murmur/murmur.jar --spring.profiles.active=prod
Restart=on-failure
RestartSec=10

[Install]
WantedBy=multi-user.target
```

```bash
sudo systemctl daemon-reload
sudo systemctl enable murmur
sudo systemctl start murmur
```

### 前端部署

```bash
cd murmur-web
npm run build
# dist/ 目录部署到 Nginx / CDN
```

Nginx 配置参考 `murmur-web/nginx.conf`。

### RAG 部署（可选）

```bash
cd rag
pip install -r requirements.txt
nohup python main.py > rag.log 2>&1 &
```

## 项目结构

```
murmur/
├── Dockerfile                  # 后端 Docker 镜像
├── docker-compose.yml          # 一键编排
├── sql/schema.sql              # 建表脚本
├── rag/                        # RAG 服务（Python LangChain）
│   ├── Dockerfile
│   ├── main.py
│   ├── chains/
│   ├── config.py
│   └── ...
├── src/main/java/com/murmur/
│   ├── ai/                     # AI 服务（RAG、记忆、调用）
│   ├── chat/                   # WebSocket 聊天
│   ├── config/                 # CORS、Sa-Token、OpenAPI
│   ├── controller/             # REST 接口
│   ├── entity/                 # 实体类
│   ├── mapper/                 # MyBatis Mapper
│   ├── service/                # 业务逻辑
│   └── util/                   # 工具类（限流、敏感词、密码）
└── src/main/resources/
    ├── application.yml         # 主配置（gitignore）
    ├── application-dev.yml     # 开发环境
    └── application-prod.yml    # 生产环境
```

## License

MIT

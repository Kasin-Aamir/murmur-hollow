# murmur

AI 树洞 —— 一个温柔倾听的匿名倾诉社区。

用户可以发帖倾诉、与 AI 角色「Ling」一对一聊天、管理每日心情记录，也可以和朋友互加好友。

## 技术栈

- **后端**: Spring Boot 3.2 + MyBatis-Plus + MySQL + Redis + Sa-Token
- **AI**: OpenAI 兼容接口（支持 DeepSeek / 通义千问 / 自定义中转）
- **WebSocket**: 实时聊天（单聊 + AI 对话）
- **RAG**: 可选，接外部 RAG 服务增强心理健康知识检索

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

### 1. 建库

```sql
CREATE DATABASE murmur DEFAULT CHARSET utf8mb4;
SOURCE sql/schema.sql;
```

### 2. 配置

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

### 3. 启动

```bash
mvn spring-boot:run
```

默认端口 8080。

### 4. 前端

前端在 `murmur-web` 目录：

```bash
cd murmur-web
npm install
npm run dev
```

## 项目结构

```
murmur/
├── sql/schema.sql          # 建表脚本
├── rag/                    # RAG 服务（Python LangChain）
├── src/main/java/com/murmur/
│   ├── ai/                 # AI 服务（RAG、记忆、调用）
│   ├── chat/               # WebSocket 聊天
│   ├── config/             # CORS、Sa-Token 配置
│   ├── controller/         # REST 接口
│   ├── entity/             # 实体类
│   ├── mapper/             # MyBatis Mapper
│   ├── service/            # 业务逻辑
│   └── util/               # 工具类（限流、敏感词、密码）
└── src/main/resources/
    ├── application.yml     # 主配置（gitignore）
    ├── application-dev.yml # 开发环境
    └── application-prod.yml # 生产环境
```

## License

MIT

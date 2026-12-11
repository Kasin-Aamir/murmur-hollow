<div align="center">

# murmur

![Java 17](https://img.shields.io/badge/Java-17-orange?style=flat-square&logo=openjdk&logoColor=white) ![Spring Boot 3.2](https://img.shields.io/badge/Spring%20Boot-3.2-6DB33F?style=flat-square&logo=springboot&logoColor=white) ![Vue 3](https://img.shields.io/badge/Vue-3-42B883?style=flat-square&logo=vuedotjs&logoColor=white) ![MySQL 8](https://img.shields.io/badge/MySQL-8-4479A1?style=flat-square&logo=mysql&logoColor=white) ![Redis 7](https://img.shields.io/badge/Redis-7-DC382D?style=flat-square&logo=redis&logoColor=white) ![RAG](https://img.shields.io/badge/RAG-LangChain%20%2B%20Chroma-2F6F6F?style=flat-square) ![LLM](https://img.shields.io/badge/LLM-OpenAI%20Compatible-412991?style=flat-square) ![Docker](https://img.shields.io/badge/Docker-compose-2496ED?style=flat-square&logo=docker&logoColor=white) ![License](https://img.shields.io/badge/License-MIT-blue?style=flat-square)

![Stars](https://img.shields.io/github/stars/Kasin-Aamir/murmur-hollow?style=flat-square) ![Last commit](https://img.shields.io/github/last-commit/Kasin-Aamir/murmur-hollow?style=flat-square)

</div>


一个**自托管**的 AI 树洞：匿名倾诉、AI 陪伴、心情记录。同一份人设与长期记忆，跟着用户走过每一次对话。

> 定位是「单机、可改造、能自己部署」的个人项目，不是多租户 SaaS。默认按 1C1G 起步，2C2G 跑得舒服。

## 为什么不是又一个 AI 聊天框

大部分「AI 树洞」止步于「输入 → 调模型 → 回一段」。这个项目多做三件事：

1. **记得住**：从对话里提取用户提过的事实（昵称、事件、偏好）存进长期记忆，下次自然引用，而不是每轮从零开始。
2. **接得住危机**：命中自残/自杀关键词时切换到更强的模型，并把心理援助热线推给用户，不让一句「抱抱你」打发掉。
3. **说得像人**：强制分条短句回复、禁止套话与暧昧、被套话时不承认自己是哪个模型。

## 功能

| 模块 | 说明 |
|---|---|
| 对话 | 与 AI 角色 Ling 一对一聊天（WebSocket），分条回复、打字动画、未读提示 |
| 记忆 | 长期记忆提取与注入，按类型与重要度组织，支持历史版本 |
| 危机识别 | 关键词命中切旗舰模型，附加热线提示与安全话术 |
| 主动问候 | 用户长时间沉默时 AI 主动开口，两轮递进，不催促 |
| 心情 | 每日打卡（开心/平静/难过/生气/焦虑/疲惫），个人统计 |
| 用户 | 邮箱验证码登录 / 密码登录、昵称邮箱密码修改、账号注销 |
| 运营 | 反馈系统、全站统计、每日彩蛋、敏感词过滤（1900+ 条） |
| RAG | 可选的知识库检索增强，心理健康知识注入 Prompt，服务挂掉自动降级 |

## 截图

**聊天** — 与 AI 角色 Ling 一对一，分条短句回复，命中危机信号会转介援助热线

![聊天](docs/images/chat.png)

**这一路的痕迹** — 陪伴天数、30 天心情分布与心情日历

![心情](docs/images/mood.png)

## 技术栈

- Java 17 / Spring Boot 3.2 / MyBatis-Plus / Sa-Token
- MySQL 8（业务与记忆）+ Redis 7（限频、在线状态、会话）
- Vue 3 / Vite 5 / Element Plus / Pinia
- 大模型：任意 OpenAI 兼容 Chat Completions 接口（DeepSeek / 通义 / 自建中转均可）
- 可选：Python RAG 服务（LangChain + ChromaDB + 本地 BGE Embedding，零 API 费用）

## 目录结构

```
backend/     Spring Boot 后端
  ai/        大模型调用、RAG 客户端、长期记忆
  chat/      WebSocket 聊天
  controller/ REST 接口
  service/   业务逻辑
  util/      限流、敏感词、密码、IP
frontend/    Vue 3 前端
  views/     聊天、个人中心、统计、管理
  store/     聊天状态、主题
rag/         Python 检索服务：入库、检索、内容审核
sql/         建表脚本
deploy/      部署手册
docs/        架构、接口、数据库与配置说明
```

分层、聊天链路与 RAG 链路见 [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md)；接口见 [`docs/API.md`](docs/API.md)；表结构见 [`docs/DATABASE.md`](docs/DATABASE.md)；环境变量见 [`docs/CONFIGURATION.md`](docs/CONFIGURATION.md)。

## 本地跑起来

前置：JDK 17、Maven、MySQL 8、Redis 7。RAG 可选，不装也能聊天。

```bash
# 1. 建库建表
mysql -uroot -p -e "CREATE DATABASE murmur DEFAULT CHARSET utf8mb4;"
mysql -uroot -p murmur < sql/schema.sql

# 2. 配置后端
cp backend/src/main/resources/application.yml.example \
   backend/src/main/resources/application.yml
#    至少填：DB_USER / DB_PASSWORD / AI_API_KEY / AI_BASE_URL / AI_MODEL

# 3. 启动后端
cd backend && mvn spring-boot:run

# 4. 启动前端
cd frontend && npm install && npm run dev
```

打开 `http://127.0.0.1:5173`，注册后即可聊天。

### 可选：把 RAG 跑起来

```bash
cd rag
pip install -r requirements.txt
cp .env.example .env        # 填 LLM key
python test_rag.py          # 先验证检索链路
python main.py              # 监听 :8100
```

然后在后端配置里把 `RAG_ENABLED` 设为 `true`、`RAG_BASE_URL` 指向 `http://127.0.0.1:8100`。

## 部署

完整流程（systemd、Nginx、HTTPS）见 [`deploy/部署手册.md`](deploy/部署手册.md)。最快的方式：

```bash
export AI_API_KEY=your-key AI_BASE_URL=https://your-endpoint/v1 AI_MODEL=your-model
docker compose --profile full up -d --build
```

首次启动自动执行建表脚本，浏览器打开 `http://localhost` 即可。

## 安全须知

- **所有凭据走环境变量**，`application.yml` 与 `rag/.env` 都已在 `.gitignore` 里，别提交。
- `CORS_ORIGINS` 默认 `*`，公网部署务必收紧为你的域名。
- 生产环境必须覆盖 `DB_PASSWORD`、`REDIS_PASSWORD`、`AI_API_KEY`；docker compose 里的默认口令只用于本地体验。
- 3306 / 6379 / 8100 不要直接暴露公网，走反代或内网。
- 发现安全问题请按 [`SECURITY.md`](SECURITY.md) 的方式反馈，不要开公开 issue。

## 已知限制

- 单实例设计，状态放 Redis，未做多副本一致性。
- AI 会话在 `message` 表里用 `to_user_id = -1` 表示，没有独立的会话表。
- 危机识别基于关键词，误判和漏判都会有，不能当临床筛查用。
- 每日全局 Token 上限写死 50 万，够个人用，多用户场景需要调整。
- RAG 的知识库是静态文档，入库一次即可，不随数据库同步。

## 免责声明

本项目是技术演示与情绪陪伴工具，**不能替代心理咨询师、精神科医生的专业诊疗**。如遇心理危机，请拨打全国心理援助热线 **400-161-9995** 或联系家人朋友。部署为公开服务前，请自行评估合规要求。

## License

MIT，见 [`LICENSE`](LICENSE)。第三方依赖授权见 [`THIRD-PARTY-NOTICES.md`](THIRD-PARTY-NOTICES.md)。

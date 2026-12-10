# Murmur RAG Service

基于 LangChain 的 RAG 检索增强 + 内容审核服务，为 Murmur 树洞的 AI 聊天提供心理健康知识检索能力。

## 做什么

用户倾诉时，AI 检索心理健康知识文档，引用专业知识给出有依据的回应，而不只是泛泛共情。

```
Murmur (Vue + Spring Boot)
    │  AI 聊天时调 RAG 服务
    ▼
murmur-rag (Python FastAPI + LangChain)
    ├── RAG Chain: 检索心理健康知识 → 增强专业回复
    ├── Moderation Chain: LLM 智能审核
    ├── ChromaDB 向量库
    └── 本地 BGE-small-zh-v1.5 做 Embedding（零 API 费用）
```

## 快速启动

### 1. 安装依赖

```bash
pip install -r requirements.txt
```

### 2. 配置

```bash
cp .env.example .env
# 编辑 .env，填入 LLM API key
```

LLM 用任意 OpenAI 兼容接口：

```env
LLM_API_KEY=填你的key
LLM_BASE_URL=https://your-llm-endpoint/v1
LLM_MODEL=your-model-name
```

Embedding 默认用本地 BGE（零费用）：

```env
EMBEDDING_PROVIDER=local
LOCAL_EMBEDDING_MODEL_PATH=./models/bge-small-zh-v1.5
```

### 3. 跑测试脚本（最简单）

```bash
python test_rag.py
```

会入库 6 篇心理健康知识文档（焦虑/失眠/压力/情绪/人际关系/考试焦虑），然后跑 5 个 RAG 查询 + 2 个审核测试。

### 4. 起服务

```bash
python main.py
# 服务监听 localhost:8100
```

### 5. 手动调 API

```bash
# 入库知识文档
curl -X POST http://localhost:8100/api/v1/ingest/docs \
  -H "Content-Type: application/json" \
  -d '{"docs": [{"title": "焦虑应对", "category": "焦虑", "content": "..."}]}'

# RAG 查询
curl -X POST http://localhost:8100/api/v1/rag/query \
  -H "Content-Type: application/json" \
  -d '{"question": "最近压力好大"}'

# 内容审核
curl -X POST http://localhost:8100/api/v1/moderate \
  -H "Content-Type: application/json" \
  -d '{"content": "加我微信买保健品"}'
```

## API

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/health` | 健康检查 |
| POST | `/api/v1/ingest/docs` | 批量入库知识文档 |
| POST | `/api/v1/ingest/text` | 入库单条文本 |
| POST | `/api/v1/rag/query` | RAG 查询 |
| POST | `/api/v1/moderate` | 内容审核 |
| GET | `/api/v1/index/status` | 向量库状态 |

## 与 Spring Boot 集成

`AiService.chat()` 里在拼 System Prompt 前会调 `ragService.retrieve()` 拿 RAG context，注入到 `【参考·心理健康知识】` 段落。RAG 服务挂了不影响主聊天流程（降级为空 context）。

知识文档是静态的，入库一次即可，不需要从数据库同步。

## License

MIT

"""
Murmur RAG 服务入口
提供 RAG 增强 + 内容审核能力
"""
import json
from fastapi import FastAPI, HTTPException
from pydantic import BaseModel
from config import settings

app = FastAPI(
    title="Murmur RAG Service",
    description="RAG 检索增强 + 内容审核",
    version="0.1.0",
)

# ── 请求/响应模型 ──


class IngestDoc(BaseModel):
    title: str = ""
    content: str
    category: str = "通用"


class IngestRequest(BaseModel):
    docs: list[IngestDoc]


class RagRequest(BaseModel):
    question: str


class RagResponse(BaseModel):
    answer: str
    sources: list[dict]


class ModerateRequest(BaseModel):
    content: str


class ModerateResponse(BaseModel):
    pass: bool
    reason: str
    category: str


# ── 健康检查 ──


@app.get("/health")
async def health():
    return {"status": "ok", "service": "murmur-rag"}


# ── 入库接口 ──


@app.post("/api/v1/ingest/docs")
async def ingest_docs(req: IngestRequest):
    """批量入库心理健康知识文档"""
    from chains.rag import ingest_documents

    docs = [d.model_dump() for d in req.docs]
    count = ingest_documents(docs)
    return {"ingested": count, "total": len(docs)}


@app.post("/api/v1/ingest/text")
async def ingest_text(req: ModerateRequest):
    """入库单条文本（用于测试/临时内容）"""
    from chains.rag import ingest_text

    count = ingest_text(req.content)
    return {"ingested": count}


# ── RAG 检索接口 ──


@app.post("/api/v1/rag/query", response_model=RagResponse)
async def rag_query(req: RagRequest):
    """RAG 查询：输入用户消息，返回增强后的 AI 回复 + 来源"""
    from chains.rag import rag_query

    result = await rag_query(req.question)
    return RagResponse(**result)


# ── 内容审核接口 ──


@app.post("/api/v1/moderate", response_model=ModerateResponse)
async def moderate(req: ModerateRequest):
    """内容审核：LLM 判断是否违规"""
    from chains.moderation import moderate

    result = moderate(req.content)
    return ModerateResponse(**result)


# ── 向量库状态 ──


@app.get("/api/v1/index/status")
async def index_status():
    """向量库状态"""
    from chains.rag import get_vectorstore

    vs = get_vectorstore()
    return {
        "collection": "mental_health_knowledge",
        "document_count": vs._collection.count() if hasattr(vs, "_collection") else "unknown",
        "persist_dir": settings.CHROMA_PERSIST_DIR,
    }


if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host=settings.HOST, port=settings.PORT)

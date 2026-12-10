"""
RAG 链：检索心理健康知识 → 增强 AI 回复
用户倾诉时，检索相关心理健康知识，AI 引用知识给出有依据的回应
"""
from langchain_chroma import Chroma
from langchain_text_splitters import RecursiveCharacterTextSplitter
from langchain_core.prompts import ChatPromptTemplate
from langchain_core.runnables import RunnablePassthrough
from langchain_core.output_parsers import StrOutputParser
from models import get_llm, get_embeddings
from config import settings

# ── 向量库 ──
_vectorstore: Chroma | None = None


def get_vectorstore() -> Chroma:
    """获取（或创建）向量库，持久化到本地"""
    global _vectorstore
    if _vectorstore is None:
        _vectorstore = Chroma(
            collection_name="mental_health_knowledge",
            embedding_function=get_embeddings(),
            persist_directory=settings.CHROMA_PERSIST_DIR,
        )
    return _vectorstore


def ingest_documents(docs: list[dict]) -> int:
    """
    批量入库心理健康知识文档

    Args:
        docs: [{"title": "...", "content": "...", "category": "焦虑/失眠/..."}, ...]

    Returns:
        入库的文档数
    """
    if not docs:
        return 0

    texts = []
    metadatas = []
    for d in docs:
        text = f"【{d.get('title', '无标题')}】\n{d.get('content', '')}"
        texts.append(text)
        metadatas.append({
            "title": d.get("title", ""),
            "category": d.get("category", "通用"),
        })

    vectorstore = get_vectorstore()
    count = vectorstore.add_texts(texts, metadatas)
    return count


def ingest_text(text: str, metadata: dict | None = None) -> int:
    """入库单条文本"""
    vectorstore = get_vectorstore()
    return vectorstore.add_texts([text], [metadata or {}])


# ── RAG Prompt ──
RAG_PROMPT = ChatPromptTemplate.from_messages([
    (
        "system",
        """你是 Ling，一个温柔的树洞倾听者。

当前用户正在向你说话。以下是一些心理健康知识参考，
但不是每条消息都需要引用——你要先判断用户现在的状态。

【心理健康知识（仅在需要时参考）】
{context}

【用户消息】
{question}

决策逻辑：
- 用户在倾诉情绪（"好累""好烦""好难过"）→ 纯倾听，共情回应，不要引用知识
- 用户在寻求建议（"怎么办""怎么改善""有什么方法"）→ 引用知识，给有依据的建议
- 用户在闲聊（"今天天气不错""吃了吗"）→ 自然接话，不要引用知识
- 用户在表达痛苦但没问建议 → 先共情，再轻轻问一句"想聊聊吗"或"需要一些建议吗"

语气要求：
1. 温柔、不评判、像朋友一样
2. 回复 1-3 句短句，用 ||| 分隔
3. 引用知识时自然融入，不要像念教科书
4. 不要承认自己是 AI 或任何大模型
5. 如果用户有危机信号（自杀/自残等），推送心理援助热线 400-161-9995
""",
    ),
    ("human", "{question}"),
])


def build_rag_chain():
    """
    构建 RAG 链：
    question → 检索心理健康知识 → 拼 prompt → LLM 生成
    """
    llm = get_llm()
    vectorstore = get_vectorstore()

    def format_docs(docs):
        return "\n\n---\n\n".join(
            f"[{d.metadata.get('category', '通用')}] {d.page_content}"
            for d in docs
        )

    rag_chain = (
        {
            "context": vectorstore.as_retriever(
                search_type="similarity",
                search_kwargs={"k": settings.TOP_K},
            ) | format_docs,
            "question": RunnablePassthrough(),
        }
        | RAG_PROMPT
        | llm
        | StrOutputParser()
    )
    return rag_chain


async def rag_query(question: str) -> dict:
    """
    RAG 查询入口

    Args:
        question: 用户消息

    Returns:
        {"answer": str, "sources": list}
    """
    chain = build_rag_chain()
    retriever = get_vectorstore().as_retriever(
        search_type="similarity",
        search_kwargs={"k": settings.TOP_K},
    )
    docs = retriever.invoke(question)
    sources = [
        {
            "title": d.metadata.get("title", ""),
            "category": d.metadata.get("category", ""),
            "content": d.page_content[:200],
            "score": 0.0,
        }
        for d in docs
    ]

    answer = chain.invoke(question)
    return {"answer": answer, "sources": sources}

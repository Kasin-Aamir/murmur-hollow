"""
LLM 和 Embedding 模型初始化
- LLM: OpenAI 兼容接口（DeepSeek / 通义千问 / OpenAI）
- Embedding: 本地 BGE-small-zh-v1.5（默认）或 OpenAI 兼容接口
"""
from langchain_openai import ChatOpenAI
from config import settings


def get_llm() -> ChatOpenAI:
    """获取 LLM 实例（OpenAI 兼容接口）"""
    return ChatOpenAI(
        api_key=settings.LLM_API_KEY,
        base_url=settings.LLM_BASE_URL,
        model=settings.LLM_MODEL,
        temperature=settings.LLM_TEMPERATURE,
    )


def get_embeddings():
    """获取 Embedding 模型实例：本地 BGE 或 API"""
    if settings.EMBEDDING_PROVIDER == "local":
        from langchain_huggingface import HuggingFaceEmbeddings

        return HuggingFaceEmbeddings(
            model_name=settings.LOCAL_EMBEDDING_MODEL_PATH,
            model_kwargs={"device": "cpu"},
        )
    else:
        from langchain_openai import OpenAIEmbeddings

        return OpenAIEmbeddings(
            api_key=settings.EMBEDDING_API_KEY,
            base_url=settings.EMBEDDING_BASE_URL,
            model=settings.EMBEDDING_MODEL,
        )

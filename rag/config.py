"""
Murmur RAG 服务配置
支持 OpenAI 兼容接口（DeepSeek / 通义千问 / OpenAI 等）
"""
import os
from dotenv import load_dotenv

load_dotenv()


class Settings:
    """全局配置，从环境变量 / .env 读取"""

    # ── LLM 配置（OpenAI 兼容接口）──
    LLM_API_KEY: str = os.getenv("LLM_API_KEY", "")
    LLM_BASE_URL: str = os.getenv("LLM_BASE_URL", "https://api.openai.com/v1")
    LLM_MODEL: str = os.getenv("LLM_MODEL", "gpt-4o-mini")
    LLM_TEMPERATURE: float = float(os.getenv("LLM_TEMPERATURE", "0.7"))

    # ── Embedding 配置 ──
    # provider: "local" 用本地 BGE 模型，"api" 用 OpenAI 兼容接口
    EMBEDDING_PROVIDER: str = os.getenv("EMBEDDING_PROVIDER", "local")
    EMBEDDING_API_KEY: str = os.getenv("EMBEDDING_API_KEY", LLM_API_KEY)
    EMBEDDING_BASE_URL: str = os.getenv("EMBEDDING_BASE_URL", LLM_BASE_URL)
    EMBEDDING_MODEL: str = os.getenv("EMBEDDING_MODEL", "text-embedding-3-small")
    # 本地 BGE 模型路径
    LOCAL_EMBEDDING_MODEL_PATH: str = os.getenv(
        "LOCAL_EMBEDDING_MODEL_PATH",
        "./models/bge-small-zh-v1.5",
    )

    # ── 向量库 ──
    CHROMA_PERSIST_DIR: str = os.getenv("CHROMA_PERSIST_DIR", "./data/chroma")

    # ── RAG 参数 ──
    TOP_K: int = int(os.getenv("TOP_K", "5"))
    CHUNK_SIZE: int = int(os.getenv("CHUNK_SIZE", "500"))
    CHUNK_OVERLAP: int = int(os.getenv("CHUNK_OVERLAP", "50"))

    # ── 服务 ──
    HOST: str = os.getenv("HOST", "0.0.0.0")
    PORT: int = int(os.getenv("PORT", "8100"))


settings = Settings()

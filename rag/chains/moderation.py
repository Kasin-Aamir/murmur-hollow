"""
内容审核链：LLM 驱动的智能审核
替代纯敏感词过滤，能理解上下文判断是否违规
"""
from langchain_core.prompts import ChatPromptTemplate
from langchain_core.output_parsers import StrOutputParser
from models import get_llm

MODERATION_PROMPT = ChatPromptTemplate.from_messages([
    (
        "system",
        """你是一个内容审核员。请判断以下内容是否违规。

【违规类型】
- 广告/ spam：推销产品、外链、二维码
- 攻击/辱骂：人身攻击、侮辱性语言
- 色情/低俗：色情内容、低俗擦边
- 政治敏感：涉及政治敏感话题
- 其他违规：违法信息、诈骗等

只回复 JSON 格式：
{{"pass": true/false, "reason": "简短原因", "category": "分类或 none"}}""",
    ),
    ("human", "{content}"),
])


def build_moderation_chain():
    """构建审核链"""
    llm = get_llm()
    return MODERATION_PROMPT | llm | StrOutputParser()


def moderate(content: str) -> dict:
    """
    审核内容

    Args:
        content: 待审核文本

    Returns:
        {"pass": bool, "reason": str, "category": str}
    """
    import json
    chain = build_moderation_chain()
    raw = chain.invoke({"content": content})
    try:
        result = json.loads(raw.strip())
    except json.JSONDecodeError:
        # LLM 输出不是合法 JSON，保守起见拦截
        return {"pass": False, "reason": "审核结果解析失败", "category": "unknown"}
    return result

"""
LLMClient — provider 无关的大模型调用适配层

背景：本项目原先全链路直接使用 `anthropic.AsyncAnthropic`，迁移到阿里云百炼
（DashScope，OpenAI 兼容模式）后，统一收敛到这一层。所有组件（意图识别、Agent
编排、记忆、工具管理、评测）都通过本适配层调用 LLM，未来切换 provider 只改这里。

设计要点：
  - 走 OpenAI 兼容协议：用 `openai.AsyncOpenAI` 指向百炼 compatible-mode 端点。
  - `create(...)` 统一返回纯文本字符串（各调用方原本就是取 `resp.content[0].text`）。
  - Anthropic 的顶层 `system=` 参数，在这里翻译成 OpenAI 的
    `messages=[{"role":"system",...}, ...]`。
  - `embed(...)` 走百炼原生 embedding（`text-embedding-v3`），替掉旧的
    字符 n-gram 哈希向量兜底；远端失败时仍可由调用方决定是否本地兜底。

环境变量（见 .env.example）：
  DASHSCOPE_API_KEY   必填
  DASHSCOPE_BASE_URL  默认 https://dashscope.aliyuncs.com/compatible-mode/v1
  DASHSCOPE_MODEL     生成模型，默认 qwen-plus
  DASHSCOPE_EMBEDDING_MODEL  embedding 模型，默认 text-embedding-v3
"""
import logging
import os
from typing import Any, Dict, List, Optional

from openai import AsyncOpenAI

logger = logging.getLogger(__name__)

DEFAULT_BASE_URL = "https://dashscope.aliyuncs.com/compatible-mode/v1"
DEFAULT_MODEL = "qwen-plus"
DEFAULT_EMBEDDING_MODEL = "text-embedding-v3"


class LLMClient:
    """provider 无关的 LLM 客户端（百炼 OpenAI 兼容模式实现）。"""

    def __init__(
        self,
        api_key: str,
        base_url: Optional[str] = None,
        model: str = DEFAULT_MODEL,
        embedding_model: str = DEFAULT_EMBEDDING_MODEL,
    ):
        if not api_key:
            raise ValueError("LLMClient 需要 api_key（DASHSCOPE_API_KEY）")
        self._client = AsyncOpenAI(
            api_key=api_key,
            base_url=base_url or DEFAULT_BASE_URL,
        )
        self.model = model
        self.embedding_model = embedding_model

    async def create(
        self,
        messages: List[Dict[str, str]],
        model: Optional[str] = None,
        max_tokens: int = 1024,
        temperature: Optional[float] = None,
        system: Optional[str] = None,
    ) -> str:
        """
        调用 chat.completions，返回纯文本回复。

        - `system`：可选的系统提示词（Anthropic 的顶层参数），这里前置为
          `{"role":"system","content":...}` 合并进 messages。
        - `temperature`：None 时不传，交由服务端默认。
        """
        final_messages: List[Dict[str, str]] = []
        if system:
            final_messages.append({"role": "system", "content": system})
        final_messages.extend(messages)

        kwargs: Dict[str, Any] = {
            "model": model or self.model,
            "messages": final_messages,
            "max_tokens": max_tokens,
        }
        if temperature is not None:
            kwargs["temperature"] = temperature

        resp = await self._client.chat.completions.create(**kwargs)
        return resp.choices[0].message.content or ""

    async def embed(self, text: str, model: Optional[str] = None) -> List[float]:
        """
        生成文本向量（百炼 text-embedding-v3，OpenAI 兼容返回 resp.data[0].embedding）。

        失败时抛异常，由调用方决定是否本地兜底。
        """
        resp = await self._client.embeddings.create(
            model=model or self.embedding_model,
            input=[text],
        )
        return list(resp.data[0].embedding)


def build_llm_client(
    api_key: str,
    base_url: Optional[str] = None,
    model: Optional[str] = None,
    embedding_model: Optional[str] = None,
) -> LLMClient:
    """按参数 + 环境变量兜底构造 LLMClient。"""
    return LLMClient(
        api_key=api_key,
        base_url=base_url or os.getenv("DASHSCOPE_BASE_URL", DEFAULT_BASE_URL),
        model=model or os.getenv("DASHSCOPE_MODEL", DEFAULT_MODEL),
        embedding_model=embedding_model
        or os.getenv("DASHSCOPE_EMBEDDING_MODEL", DEFAULT_EMBEDDING_MODEL),
    )

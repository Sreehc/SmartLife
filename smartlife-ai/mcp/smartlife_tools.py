"""
SmartLife 业务回调工具 —— smartlife-ai 通过这些工具回调 smartlife-server 的内部 REST，
获取真实业务数据（订单 / 券 / 商户 / 评论 / 内容 / 榜单）。

设计要点（集成设计 §4.1、约束 C1/C2）：
  - 每个工具的 handler 用 httpx 调 smartlife-server 的 /internal/chat-tools/* 接口。
  - user_id 从 handler 的 context 透传（context["user_id"]），绝不由 LLM 生成——
    防止越权；smartlife-server 侧还会再次校验资源归属。
  - 携带 X-Internal-Token 头（共享内部 token），smartlife-server 侧内部拦截器校验。
  - smartlife-server 不可用时抛异常，由 MCPToolManager 的熔断 + fallback 兜底。

环境变量：
  SMARTLIFE_BASE_URL       smartlife-server 内网地址，默认 http://smartlife-server:8080
  SMARTLIFE_INTERNAL_TOKEN 双向共享的内部 token
"""
import logging
import os
from typing import Any, Dict, Optional

import httpx

logger = logging.getLogger(__name__)

_BASE_URL = os.getenv("SMARTLIFE_BASE_URL", "http://smartlife-server:8080")
_INTERNAL_TOKEN = os.getenv("SMARTLIFE_INTERNAL_TOKEN", "")
_TIMEOUT = float(os.getenv("SMARTLIFE_CALLBACK_TIMEOUT", "5.0"))


def _make_handler(path: str):
    """构造一个回调 smartlife-server 内部接口的 async handler。"""

    async def handler(params: Dict[str, Any], context: Optional[Dict[str, Any]]):
        # user_id 从 context 透传（C1），不信任 LLM 编造
        user_id = None
        if context:
            user_id = context.get("user_id")
        body: Dict[str, Any] = {
            "userId": int(user_id) if user_id is not None and str(user_id).isdigit() else user_id,
            "arguments": params or {},
        }
        headers = {"X-Internal-Token": _INTERNAL_TOKEN}
        async with httpx.AsyncClient(timeout=_TIMEOUT) as client:
            resp = await client.post(f"{_BASE_URL}{path}", json=body, headers=headers)
            resp.raise_for_status()
            payload = resp.json()
        # smartlife-server 统一用 ApiResponse<T> 包装，取 data
        if isinstance(payload, dict):
            return payload.get("data", payload)
        return payload

    return handler


def register_smartlife_tools(tool_manager) -> None:
    """把 SmartLife 业务回调工具注册到 MCPToolManager。"""
    # 延迟导入，避免与 tool_manager 的模块加载顺序耦合
    from mcp.tool_manager import Tool

    def make_tool(name: str, description: str, path: str, schema_props: Dict[str, Any], required):
        def fallback(params, context, error):
            return {
                "fallback": True,
                "error": error,
                "message": "暂时查询不到实时业务数据，请稍后重试或转人工客服。",
            }

        return Tool(
            name=name,
            description=description,
            handler=_make_handler(path),
            schema={"type": "object", "properties": schema_props, "required": required},
            cache_ttl=0.0,          # 订单/券等实时数据不缓存
            fallback=fallback,
        )

    tools = [
        make_tool("get_order_status", "查询用户订单状态与核销码", "/internal/chat-tools/order-status",
                  {"orderNo": {"type": "string"}}, ["orderNo"]),
        make_tool("list_coupons", "查询商户可用优惠券", "/internal/chat-tools/coupons",
                  {"merchantId": {"type": "integer"}, "cityId": {"type": "integer"}}, []),
        make_tool("query_merchant", "查询商户详情与推荐理由", "/internal/chat-tools/merchant",
                  {"merchantId": {"type": "integer"}, "keyword": {"type": "string"},
                   "cityId": {"type": "integer"}}, []),
    ]
    for tool in tools:
        tool_manager.register(tool)
    logger.info(f"已注册 {len(tools)} 个 SmartLife 业务回调工具")

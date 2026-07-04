# SmartLife × smartlife-ai 智能客服集成设计文档

> 版本：v1（设计稿，待评审）
> 日期：2026-07-04
> 状态：设计阶段，尚未开始编码
> 关联文档：[06-AI客服.md](./06-AI客服.md)、[03-系统设计.md](./03-系统设计.md)、[04-数据库设计.md](./04-数据库设计.md)

---

## 0. TL;DR

把 smartlife-ai（Python/FastAPI 的 LLM 客服大脑）作为**独立 AI 微服务**接入 SmartLife。SmartLife 的 `ChatService` 从"自己用关键词规则回答"升级为"调用 smartlife-ai 获取智能回复 + 落库 + 降级兜底"；smartlife-ai 需要真实业务数据（订单 / 券 / 商户 / 评论）时，**回调 SmartLife 的内部 REST 接口**。

- 集成路线：**路线 A — smartlife-ai 独立微服务，HTTP 调用**
- 业务数据获取：**smartlife-ai 回调 SmartLife 内部 REST**
- 记忆事实源：**MySQL 为事实源（会话/消息/审计），smartlife-ai 存 AI 记忆（Redis 工作记忆 + Chroma 情景记忆/画像）**
- 大模型：**阿里云百炼（DashScope，OpenAI 兼容模式）** — 生成用 `qwen-plus`、embedding 用 `text-embedding-v3`（型号可调）；需把 smartlife-ai 从 anthropic SDK 迁移到 openai SDK 并指向百炼 compatible-mode 端点，见 §7
- 关键原则：**smartlife-ai 不可用时，SmartLife 自动回落到现有规则客服（`ChatHostService` + `FaqToolServer`），对用户无感知**

---

## 1. 背景与目标

### 1.1 现状

**SmartLife 侧**（`com.smartlife.modules.chat`）已经有一套完整的客服工程骨架：

- REST 层 `ChatController`，路由前缀 `/api/v1/chat/sessions`，含创建会话、拉消息、发消息、转人工、关闭五个接口，全部走 JWT（`@CurrentUser AuthenticatedUser`）。
- `ChatService` 负责会话/消息落库、事务、上下文构建、工具调用日志。
- `ChatHostService`：**关键词规则**解析意图（`售后/退款 → create_after_sale_ticket`、`订单/核销码 → get_order_status` 等）。
- `ChatMcpClient`：进程内"类 MCP"分发器，按工具名路由到 5 个领域 ToolServer，带参数白名单校验。
- 领域 ToolServer：`MerchantToolServer` / `OrderToolServer` / `ContentToolServer` / `RankingToolServer` / `FaqToolServer`，**直接连真实业务 Service 和 DB**。
- 三张表：`chat_session`（会话，状态 OPEN/CLOSED/TRANSFERRED）、`chat_message`（消息）、`ai_tool_call_log`（工具调用审计）。

**缺的是"脑子"**：意图靠关键词硬匹配，回答靠模板拼接，没有真正的自然语言理解、多轮记忆、知识库检索。

**smartlife-ai 侧**恰好相反，有完整的 LLM 客服大脑：

- 意图识别（LLM 语义 + 向量 + 关键词三路融合投票）
- 多 Agent 路由编排（通用 / 技术 / 账单 / 人工升级）
- 三级记忆（Redis 工作记忆 + ChromaDB 情景记忆 + 用户画像）
- RAG 知识库（ChromaDB 向量检索 + 查询改写 + 重排 + 熔断降级）
- 在线监控 + 评测框架

但 smartlife-ai 的工具和知识库是**通用演示数据**（默认 6 篇 FAQ），没有接 SmartLife 的真实订单 / 券 / 商户。

### 1.2 目标

用最小改造把两者的长处组合起来：

- **smartlife-ai 的大脑** + **SmartLife 的真实业务工具与数据** = 真正可用的智能客服。
- 保留 SmartLife 现有的会话/审计/降级工程能力不动摇（MySQL 仍是事实源）。
- smartlife-ai 挂掉时无缝回落到现有规则客服，保证客服功能的高可用。

### 1.3 非目标（本期不做）

- 不把 smartlife-ai 的 Python 代码重写进 Java（那是路线 B，本期不选）。
- 不把两个代码库合并进一个仓库。
- 不引入 Spring AI（后续如需单栈化再评估）。
- 不改动 SmartLife 前端 `ChatSessionPage` 的现有交互协议（返回结构保持兼容，见 §6）。

---

## 2. 总体架构

```
┌─────────────────────────────────────────────────────────────────────┐
│                          用户 (mobile-web)                            │
│                        ChatSessionPage                                │
└───────────────────────────────┬─────────────────────────────────────┘
                                 │ POST /api/v1/chat/sessions/{id}/messages
                                 │ (JWT)
                                 ▼
┌─────────────────────────────────────────────────────────────────────┐
│                      SmartLife 后端 (Spring Boot)                     │
│                                                                       │
│  ChatController → ChatService                                         │
│                     │                                                 │
│    ①落库用户消息      │  ②调用大脑                                       │
│    ⑤落库AI回复+审计   │                                                │
│                     ▼                                                 │
│              SmartLifeAiClient (新增, RestClient)                        │
│                     │  失败/超时                                       │
│                     │────────────► ChatHostService (规则降级, 保留)   │
│                     │                                                 │
│  ┌──────────────────┼───────────────────────────────────────────┐   │
│  │ 内部工具 REST (新增, /internal/chat-tools/**, 仅内网+内部token) │   │
│  │   复用 OrderService / MerchantService / ... 真实业务逻辑        │   │
│  └──────────────────▲───────────────────────────────────────────┘   │
│                     │ ④工具回调                                       │
└─────────────────────┼─────────────────────────────────────────────────┘
                      │ ③ POST /chat            │ ④ 工具执行时回调
                      ▼                         │
┌─────────────────────────────────────────────┼───────────────────────┐
│                    smartlife-ai (FastAPI)         │                       │
│                                               │                       │
│   /chat: 记忆读取 → RAG → 意图识别 → Agent 路由 → 工具执行 ──────────┘   │
│                                          │                            │
│   ┌──────────────────────────────────────┼──────────────────────┐    │
│   │ 记忆: Redis(工作记忆) + ChromaDB(情景记忆/画像)                │    │
│   │ 工具: SmartLifeTool (httpx 回调 SmartLife 内部 REST)          │    │
│   │ 知识库: ChromaDB (灌入 SmartLife 真实 FAQ)                     │    │
│   │ LLM: 阿里云百炼 qwen (OpenAI 兼容模式)                       │    │
│   └─────────────────────────────────────────────────────────────┘    │
└───────────────────────────────────────────────────────────────────────┘
```

### 2.1 一次问答的完整时序

```
用户发消息
  │
  ▼
ChatService.sendMessage(userId, sessionId, request)
  │
  ├─ ① 落库用户消息 (chat_message, sender_type=USER)          [MySQL 事务]
  │
  ├─ ② 组装 smartlife-ai 请求 (message + user_id + conv_id + 业务上下文)
  │      调用 SmartLifeAiClient.chat(...)
  │        │
  │        ▼  ③ POST http://smartlife-ai:8000/chat  (内部 token)
  │      smartlife-ai:
  │        - 读记忆 (Redis + Chroma, key = user_id/conv_id)
  │        - RAG 检索 (SmartLife FAQ 知识库)
  │        - 意图识别 (LLM 三路融合)
  │        - Agent 路由 + LLM 生成
  │        - 需要业务数据时:
  │            ④ 工具回调 POST http://smartlife-server:8080/internal/chat-tools/...
  │               (返回真实订单/券/商户数据)
  │        - 写记忆
  │        └─ 返回 {response, intent, agent_type, escalated, ...}
  │
  ├─ (smartlife-ai 超时/报错 → ChatHostService 规则降级, fallbackUsed=true)
  │
  ├─ ⑤ 落库 AI 回复 (chat_message, sender_type=AI)             [MySQL 事务]
  ├─ ⑤ 落库工具调用审计 (ai_tool_call_log)                     [MySQL 事务]
  ├─ ⑤ 更新 last_message_at, 写消息中心通知
  │
  ▼
返回 ChatReplyResponse 给前端
```

### 2.2 为什么选路线 A

| 维度 | 路线 A（独立微服务，选中） | 路线 B（Spring AI 重写） |
|------|--------------------------|-------------------------|
| smartlife-ai 已有能力复用 | 全部保留 | 基本作废，需重造 |
| 技术栈 | 双栈（Java + Python） | 单栈（Java） |
| 上线速度 | 快 | 慢 |
| 运维复杂度 | 较高（多一个服务 + Redis/Chroma） | 低 |
| 业务数据访问 | 跨服务回调 | 原生 DB 访问 |

smartlife-ai 的核心价值就是那套 Python LLM 编排（三路投票意图识别、多 Agent、RAG、三级记忆、LLM-as-Judge 评测）。路线 B 会把这些价值扔掉一大半，所以选路线 A。若后续"单栈运维"成为硬约束，可在路线 A 稳定后按 §11 逐步演进到 B。

---

## 3. SmartLife 侧改造

### 3.1 新增 smartlife-ai 客户端

新增 `com.smartlife.modules.chat.integration.SmartLifeAiClient`（用 Spring 6 `RestClient`）：

```
职责：
  - chat(SmartLifeAiChatRequest): SmartLifeAiChatResponse
  - 配置化 base-url、内部 token、connect/read 超时
  - 超时/连接失败/5xx → 抛受检异常, 由 ChatService 捕获后降级
  - 可选：熔断（Resilience4j 或自研简单计数器），连续失败 N 次后短路直接降级，避免每次都等超时
```

请求体 `SmartLifeAiChatRequest`（对齐 smartlife-ai `/chat` 的 `ChatRequest`，见 §5.1）：

```json
{
  "message": "我的订单到哪了",
  "user_id": "10086",
  "conv_id": "session-4021",
  "biz_context": {
    "merchantId": 55,
    "merchantName": "楠火锅",
    "orderId": 4021,
    "orderNo": "SO20260704xxxx",
    "sourcePage": "ORDER_DETAIL"
  }
}
```

> 说明：`conv_id` 建议直接用 SmartLife 的 `sessionId`（字符串化），这样 smartlife-ai 的记忆键与 SmartLife 会话一一对应，天然打通多轮上下文。`user_id` 用 SmartLife 的 `userId`。`biz_context` 由现有 `ChatSessionContext` 转换而来，让 smartlife-ai 拿到当前商户/订单上下文，减少它反向查询的次数。

### 3.2 改造 `ChatService.sendMessage`

保持事务边界和落库逻辑不变，只把"生成回复"那一段从 `chatHostService.reply(...)` 换成"优先 smartlife-ai、失败降级规则客服"：

```
现状 (ChatService.java:110-120):
    result = chatHostService.reply(sessionId, userId, context, request.content());
    // catch → chatHostService.fallback(...)

改造后 (伪代码):
    ToolExecutionResult result;
    try {
        SmartLifeAiChatResponse ai = smartLifeAiClient.chat(buildAiChatRequest(userId, sessionId, context, content));
        result = toToolExecutionResult(ai);          // 见 §6.2 映射
        if (ai.escalated()) {
            markTransferPending(sessionId, ai);        // 映射到 transfer_status=PENDING
        }
        writeToolLog(..., "SUCCESS", latency, false, null);
    } catch (SmartLifeAiUnavailableException ex) {
        // 降级：走现有规则客服，行为与今天完全一致
        result = chatHostService.reply(sessionId, userId, context, content);
        writeToolLog(..., "DEGRADED", latency, true, ex.getMessage());
    }
```

要点：
- **落库、审计、消息中心通知、`last_message_at` 更新逻辑完全复用**，不动。
- smartlife-ai 成功但内部走了降级（如它自己的知识库挂了），仍算 SUCCESS，用 `fallbackUsed` 透传。
- SmartLife 侧 smartlife-ai 整体不可用才算 `DEGRADED`，此时回落规则客服。
- **注意：`DEGRADED` 是本次新增的 `call_status` 枚举值**，现有代码只用 `SUCCESS`/`FAILED`。实施时需将其正式纳入（如枚举类/常量），不要当作笔误改回 `FAILED`。字段 `call_status VARCHAR(32)` 已可容纳，无需改表结构。
- `ai_tool_call_log.tool_name` 记录 smartlife-ai 返回的实际 `intent`/工具名或 `smartlife_ai_chat`；`request_payload` 记 message + biz_context，`response_payload` 记 smartlife-ai 完整响应，便于审计与回归。

### 3.3 新增内部工具 REST（供 smartlife-ai 回调）

新增控制器 `com.smartlife.modules.chat.integration.ChatToolInternalController`，前缀 `/internal/chat-tools`，**不经过 JWT 拦截器，改用内部 token 校验，且只允许内网访问**（见 §8 安全）。

这些接口把现有 ToolServer / 业务 Service 的能力暴露成 REST。**内部逻辑直接复用现有 Service，不重写业务规则**：

| 内部接口 | 复用现有逻辑 | 入参 | 出参要点 |
|---------|-------------|------|---------|
| `POST /internal/chat-tools/order-status` | `OrderService.detail` | userId, orderNo | 订单状态、核销码、售后状态 |
| `POST /internal/chat-tools/after-sale` | `OrderService.applyAfterSale` | userId, orderNo, reason | 售后受理结果 |
| `POST /internal/chat-tools/merchant` | `MerchantToolServer.queryMerchant` | merchantId / keyword / cityId | 商户卡片 |
| `POST /internal/chat-tools/coupons` | `MerchantToolServer.listCoupons` | merchantId / cityId | 可用券列表 |
| `POST /internal/chat-tools/reviews-summary` | `MerchantToolServer.summarizeReviews` | merchantId | 评论摘要 |
| `POST /internal/chat-tools/posts` | `ContentToolServer.searchPosts` | keyword / cityId | 内容/攻略列表 |
| `POST /internal/chat-tools/guide-summary` | `ContentToolServer.getGuideSummary` | postId / merchantId | 攻略摘要 |
| `POST /internal/chat-tools/rankings` | `RankingToolServer.listRankings` | boardType / cityId / categoryId | 榜单 |

> 关键安全约束：所有涉及用户私有数据的接口（订单、售后）**必须显式传 userId 并在服务端校验归属**——smartlife-ai 不是可信来源，绝不能让它传一个 orderNo 就能查任意人的订单。现有 `OrderService.detail(userId, orderNo)` 已经带 userId 归属校验，直接复用即可。参数白名单沿用 `ChatMcpClient.ensureWhitelistedArguments` 的思路。

### 3.4 转人工映射

smartlife-ai 返回 `escalated=true`（它的 `ESCALATION` Agent 触发）时，SmartLife 复用现有 `transfer` 逻辑，把 `chat_session.transfer_status` 置为 `PENDING`、`status` 保持或置 `TRANSFERRED`，并写一条 SYSTEM 消息。这与用户主动点"转人工"走同一套落库路径，只是触发方从用户变成 AI。

### 3.5 配置项（`application.yml` / `SmartLifeProperties`）

```yaml
smartlife:
  smartlife-ai:
    enabled: true                       # 总开关，false 时永远走规则客服
    base-url: http://smartlife-ai:8000
    internal-token: ${SMARTLIFE_AI_INTERNAL_TOKEN}   # 双向调用共享的内部 token
    connect-timeout: 1s
    read-timeout: 8s                    # LLM 响应较慢，读超时给足
    circuit-breaker:
      failure-threshold: 5              # 连续失败 5 次熔断
      open-duration: 30s                # 熔断 30s 后半开试探
```

`enabled=false` 是一个重要的灰度/回滚开关：一键切回今天的纯规则客服。

---

## 4. smartlife-ai 侧改造

### 4.1 新增 SmartLife 回调工具

在 `mcp/tool_manager.py` 里新增一批指向 SmartLife 内部接口的工具（替换/补充默认演示工具）。每个工具的 `handler` 用 `httpx` 调用 SmartLife 内部 REST：

```python
# 伪代码示意
def make_smartlife_tool(path: str):
    async def handler(params, context):
        headers = {"X-Internal-Token": SMARTLIFE_INTERNAL_TOKEN}
        # user_id 从 context 透传, 不信任 LLM 编造
        body = {"userId": context["user_id"], **params}
        resp = await httpx_client.post(f"{SMARTLIFE_BASE_URL}{path}",
                                       json=body, headers=headers, timeout=5.0)
        resp.raise_for_status()
        return resp.json()
    return handler

tool_manager.register(Tool(
    name="get_order_status",
    description="查询用户订单状态与核销码",
    handler=make_smartlife_tool("/internal/chat-tools/order-status"),
    schema={"type": "object", "properties": {"orderNo": {"type": "string"}},
            "required": ["orderNo"]},
    fallback=order_status_fallback,       # SmartLife 不可用时的兜底
    cache_ttl=0,                           # 订单/券这类实时数据不缓存或短缓存
))
```

要点：
- **`user_id` 由 smartlife-ai 从会话上下文透传，不允许 LLM 生成**——防止越权查询。SmartLife 侧再次校验归属，双重保险。
- 保留 smartlife-ai 现有的熔断器 + fallback 机制：SmartLife 内部接口挂了，smartlife-ai 走 fallback，返回"暂时查不到，建议稍后重试或转人工"。
- 知识类查询（FAQ）仍走 smartlife-ai 自己的 ChromaDB 知识库；业务实时数据（订单/券/商户）走回调 SmartLife。

### 4.2 知识库灌入 SmartLife 真实 FAQ

- **数据来源已定：复用 SmartLife 现有的 `admin_chat_config`（运营已配置的客服 FAQ/开关）**，不需运营另行整理文档。
- 把 `admin_chat_config` 里的问答通过 smartlife-ai 的 `/knowledge/add` / `/knowledge/upload` 接口灌入，替换默认那 6 篇演示文档。
- 做一个初始化脚本/一次性任务：SmartLife 启动（或运营更新 FAQ）后把 `admin_chat_config` 的问答推送给 smartlife-ai，保持知识库与运营配置同步。

### 4.3 身份与记忆键对齐

- smartlife-ai 的 `user_id` = SmartLife `userId`。
- smartlife-ai 的 `conv_id` = SmartLife `sessionId`。
- 这样 smartlife-ai 的 Redis 工作记忆、Chroma 情景记忆/用户画像天然按 SmartLife 的用户和会话组织，跨系统一致。

### 4.4 收紧安全

- CORS 从 `allow_origins=["*"]` 收紧到只允许 SmartLife 后端来源 / 内网。
- `/chat` 及内部接口加内部 token 校验中间件（校验 SmartLife 传来的 `X-Internal-Token`）。
- smartlife-ai 部署在内网，不直接对公网暴露（公网入口只有 SmartLife 的 `/api/v1/chat/**`）。

---

## 5. 接口契约

### 5.1 smartlife-ai `/chat`（现有，需扩展 biz_context）

**现状请求**（`api/main.py` `ChatRequest`）：

```python
class ChatRequest(BaseModel):
    message: str
    user_id: str = "anonymous"
    conv_id: Optional[str] = None
```

**需扩展**为携带业务上下文：

```python
class ChatRequest(BaseModel):
    message: str
    user_id: str = "anonymous"
    conv_id: Optional[str] = None
    biz_context: Optional[Dict[str, Any]] = None   # 新增: merchantId/orderNo 等
```

**响应**（`ChatResponse`，基础字段现状即可用，SmartLife 负责映射；方案 2 下需额外增加 `structured_data` 字段以支持结构化卡片，见 §6.2）：

```python
class ChatResponse(BaseModel):
    conv_id: str
    response: str
    intent: str
    agent_type: str
    escalated: bool
    latency_ms: float
    knowledge_used: bool = False
```

### 5.2 SmartLife 内部工具接口（新增）

统一约定：

- 前缀 `/internal/chat-tools`，仅内网 + `X-Internal-Token` 校验。
- 请求体统一含 `userId`（smartlife-ai 透传，服务端校验归属）。
- 响应体统一用现有 `ApiResponse<T>` 包装，`data` 为工具结果。
- 涉及私有数据的接口若 userId 与资源不匹配，返回业务错误码（复用现有 `ErrorCode`），smartlife-ai 侧转 fallback。

示例 — 订单状态：

```
POST /internal/chat-tools/order-status
Header: X-Internal-Token: <token>
Body:   { "userId": 10086, "orderNo": "SO20260704xxxx" }

200 OK
{
  "code": 0,
  "message": "success",
  "data": {
    "orderNo": "SO20260704xxxx",
    "status": "PAID",
    "verifyCode": "8823",
    "payTime": "2026-07-04 12:30:00",
    "afterSaleStatus": null
  }
}
```

（其余接口结构类似，字段对齐现有 ToolServer 的 `payload`。）

---

## 6. 前端与回复结构兼容

### 6.1 保持前端协议不变

`ChatController` 的对外接口（路由、`ChatReplyResponse` 结构）**保持不变**，前端 `ChatSessionPage` 无需改动即可用上智能回复。改造完全发生在 `ChatService` 内部。

### 6.2 smartlife-ai 响应 → `ToolExecutionResult` 映射

smartlife-ai 返回的是纯文本 `response`，而 SmartLife 现有回复支持结构化卡片（`ChatCardPayload`，如 `ORDER_STATUS` 卡片）。映射策略：

| smartlife-ai 字段 | SmartLife `ToolExecutionResult` 字段 | 说明 |
|--------------|--------------------------------------|------|
| `response` | `content` | AI 生成的自然语言回复 |
| `intent` | `toolName`（或记为 `smartlife_ai_chat`） | 用于审计 |
| —（smartlife-ai 工具结果） | `cards` | 见下 |
| `escalated` | 触发 transfer 逻辑 | 不放 content |
| — | `messageType` | 有卡片时 `TEXT_WITH_CARD`，否则 `TEXT` |
| `false` / `knowledge_used` | `fallbackUsed` | smartlife-ai 整体降级才 true |

**卡片如何来（已定：方案 2，保留结构化卡片）**：

- **方案 2（已选）**：smartlife-ai 的 `ChatResponse` 扩展一个 `structured_data` 字段，把工具回调拿到的关键数据（如订单状态）结构化带回，SmartLife 映射成 `ChatCardPayload`，保留现有卡片体验（如 `ORDER_STATUS` 卡片）。
  - smartlife-ai 侧：在 `/chat` 响应里增加 `structured_data`（工具回调 SmartLife 拿到的原始业务字段，如 orderNo/status/verifyCode），并透传触发的 `intent`/工具名。
  - SmartLife 侧：`SmartLifeAiClient` 拿到 `structured_data` 后，按 `intent`/工具名映射成对应 `cardType`（`ORDER_STATUS` 等）与 `ChatCardPayload`，`messageType` 置 `TEXT_WITH_CARD`。
- 方案 1（纯文本，已放弃）：仅返回文本、无卡片，体验有回退，不采用。

### 6.3 兼容性风险

现有前端可能依赖某些 `messageType` / `cardType`。改造前需确认 `ChatSessionPage` 对 `TEXT` 和 `TEXT_WITH_CARD` 两种渲染分支都正常：转人工/兜底类回复走 `TEXT`（规则客服的 FAQ 兜底本来就是 `TEXT`），带业务卡片的回复走 `TEXT_WITH_CARD`（方案 2 下由 `structured_data` 映射，见 §6.2）。

---

## 7. 大模型迁移：anthropic → 阿里云百炼（DashScope，OpenAI 兼容模式）

**已定方案：生成与 embedding 统一走阿里云百炼（DashScope）**，通过其 **OpenAI 兼容模式**接入，即用 `openai` SDK 指向百炼的 compatible-mode 端点。这样单一 provider、代码改动最小，且生成和 embedding 共用同一个 client。

- 端点：`https://dashscope.aliyuncs.com/compatible-mode/v1`
- 生成模型：`qwen-plus`（型号名以百炼实际可用为准，可按成本/效果调整为 `qwen-max`/`qwen-turbo`）
- Embedding 模型：`text-embedding-v3`（百炼原生 embedding，替掉现在的哈希向量兜底）
- API key：阿里云百炼 `DASHSCOPE_API_KEY`

smartlife-ai 现在**全链路基于 `anthropic` SDK**，迁移到百炼（OpenAI 兼容）需要改动多个调用点：

### 7.1 受影响的文件

| 文件 | 用途 | 改造 |
|------|------|------|
| `api/main.py` | `_anthropic_cfg()` 读 `ANTHROPIC_*` 环境变量 | 改为读 `DASHSCOPE_*`（base_url + api_key + model），或抽象成 provider 配置 |
| `core/intent_recognizer.py` | LLM 意图分类 + 实体提取 + **embedding 向量路** | 改 client；embedding 改用百炼 `text-embedding-v3` 真实向量，替掉哈希兜底 |
| `agents/agent_orchestrator.py` | 各 Agent 的 LLM 对话生成 | 改 client 与消息格式 |
| `memory/conversation_memory.py` | 记忆摘要、用户画像提炼 | 改 client |
| `mcp/tool_manager.py` | 查询改写、LLM-as-reranker | 改 client |
| `evaluation/evaluator.py` | LLM-as-Judge | 改 client |
| `requirements.txt` | `anthropic==0.40.0` | 替换为 `openai==<pin>`（用兼容模式，无需 `dashscope` 原生包） |

### 7.2 改造要点与收益

- **消息格式差异**：Anthropic 的 `system` 是顶层参数；OpenAI 兼容接口放在 `messages` 数组里 `role=system`。需要统一封装一个 LLM 调用适配层，避免散落各处。
- **为什么用兼容模式**：百炼支持 `openai` SDK 直连，只需改 `base_url` + `api_key` + `model`，生成和 embedding 都走同一套 `openai` client，是改动量最小的路径。若后续要用百炼特有能力，再考虑原生 `dashscope` SDK。
- **收益 — embedding 变准**：smartlife-ai 现在因为 Anthropic 官方 SDK 无 embedding 资源，意图识别的向量路用的是**纯 Python 字符 n-gram 哈希向量兜底**。切到百炼 `text-embedding-v3` 后是真实语义 embedding，意图识别向量路的准确度会明显提升。
- **知识库 embedding**：smartlife-ai 知识库/记忆用的是 ChromaDB **内置** MiniLM embedding，与 LLM provider 无关，**不受本次迁移影响**，无需改动。（若后续想让知识库也用百炼 embedding，需单独接入 ChromaDB 的自定义 embedding function，本期不做。）
- **建议**：借这次迁移把 LLM 调用抽象成一个 `LLMClient` 接口（provider 无关），未来切换模型只改一处。因为走的是 OpenAI 兼容协议，将来切回 OpenAI 官方或其他兼容 provider（DeepSeek 等）只需改配置。

### 7.3 成本与延迟

- 每次问答会有 1~N 次 LLM 调用（意图识别 + 生成 + 可能的查询改写/重排），比今天的规则客服延迟高（秒级）。SmartLife 侧 `read-timeout` 需给足（建议 8s），并保留规则客服快速兜底。
- 需要阿里云百炼 `DASHSCOPE_API_KEY`、预算监控。smartlife-ai 已有 `/monitor` 和 Prometheus，可扩展 token/成本指标。

---

## 8. 安全设计

网络暴露一个新的内部服务和一组内部接口，安全必须显式设计：

1. **内部接口鉴权**：`/internal/chat-tools/**` 和 smartlife-ai `/chat` 都用共享 `X-Internal-Token` 校验；token 放环境变量/密钥管理，不进代码库。SmartLife 侧对该前缀单独放行 JWT 拦截器但强制内部 token 校验。
2. **网络隔离**：smartlife-ai 只在内网可达；公网入口只有 SmartLife 的 `/api/v1/chat/**`（走 JWT）。Nginx / 安全组限制 smartlife-ai 端口不对外。
3. **越权防护（重点）**：smartlife-ai 不是可信来源。所有涉及用户私有数据的内部接口必须显式接收 `userId` 并**在 SmartLife 服务端校验资源归属**（复用现有 `OrderService.detail(userId, orderNo)` 的归属校验）。LLM 不得生成/篡改 `userId`——它由 SmartLife 发起时注入、smartlife-ai 全程透传。
4. **参数白名单**：内部接口沿用 `ChatMcpClient.ensureWhitelistedArguments` 的白名单思路，只接受预期参数，拒绝越权字段。
5. **CORS 收紧**：smartlife-ai 去掉 `allow_origins=["*"]`。
6. **审计**：所有 AI 回复与工具调用继续写 `ai_tool_call_log`，含 trace_id、请求/响应快照，便于事后追溯与合规。
7. **PII / 密钥**：百炼 `DASHSCOPE_API_KEY`、内部 token 通过环境变量注入；smartlife-ai 现有 `docker-compose` 默认弱密码（`smartlifeai123`/`admin`）在接入前必须改掉。

---

## 9. 数据与记忆职责划分

| 数据 | 事实源 | 位置 | 说明 |
|------|--------|------|------|
| 会话主数据 (状态/转人工/关闭) | **MySQL** | `chat_session` | SmartLife 唯一事实源 |
| 会话消息 (用户/AI/系统) | **MySQL** | `chat_message` | 前端展示、审计以此为准 |
| 工具调用审计 | **MySQL** | `ai_tool_call_log` | 含 smartlife-ai 调用记录 |
| AI 工作记忆 (近期多轮) | smartlife-ai | Redis (db 1) | 供 LLM 上下文，24h TTL，可重建 |
| AI 情景记忆 (跨会话语义) | smartlife-ai | ChromaDB | 供 LLM 检索，非事实源 |
| 用户画像 | smartlife-ai | ChromaDB | LLM 提炼，非事实源 |
| FAQ 知识库 | 运营配置 (源在 SmartLife) | smartlife-ai ChromaDB | 从 SmartLife 灌入 |

原则：**MySQL 丢不得（事实源），smartlife-ai 的 Redis/Chroma 可重建（缓存/加速层）**。smartlife-ai 记忆丢失最多是"AI 忘了上下文"，不影响会话/订单等业务事实。因此 smartlife-ai 的 Redis/Chroma 不需要与 MySQL 做强一致，异步、最终一致即可。

### 9.1 Redis 复用方案（已定：单实例 + DB 分区）

SmartLife 后端（smartlife-server）自己用 Redis（二级缓存、秒杀 Lua），smartlife-ai 也要 Redis（工作记忆）。**方案已确定：两者共用同一个 Redis 实例，按 database index 物理隔离 key 空间**：

| DB index | 归属 | 用途 |
|----------|------|------|
| `db 0` | smartlife-server（Spring Boot 后端） | 二级缓存 + 秒杀 Lua（`flashsale*`），维持现状 |
| `db 1` | smartlife-ai（FastAPI AI 服务） | LLM 对话工作记忆（24h TTL 列表） |

这样单实例即可运维，`FLUSHDB` 只影响单个 db、互不干扰，也避免了 key 冲突。smartlife-ai 的 `REDIS_URL` 已指向 `.../1`（`.env`、`.env.example`、代码默认值均已改为 db 1）。

注意事项：
- **认证需统一**：若 Redis 开启密码，两侧连接串都要带同一密码；当前 smartlife-server 的 `application.yml` 连的是本地无密码 Redis，接入统一实例时需对齐。
- **连接与内存共享**：秒杀高峰期两侧共享同一实例的连接数/内存，需评估 `maxmemory` 与连接池上限；如后续压力过大，可再升级为独立实例（分区方案不变，仅改 host）。

---

## 10. 部署与运维

- smartlife-ai 带一套 `docker-compose`（redis / chromadb / prometheus / smartlife-ai / nginx）。接入 SmartLife 时：
  - Redis：**单实例 + DB 分区**，smartlife-server 用 db 0、smartlife-ai 用 db 1（见 §9.1）。部署重写时以此为准。
  - ChromaDB / Prometheus：smartlife-ai 自带即可，或并入 SmartLife 的监控体系。
- 两服务间网络：同一内网 / docker network，smartlife-server 通过服务名 `smartlife-ai:8000` 访问，smartlife-ai 通过 `smartlife-server:8080`（内部接口）回调。
- 健康检查：smartlife-server 启动不强依赖 smartlife-ai（`enabled` 开关 + 降级保证）；smartlife-ai `/health` 纳入监控。
- 上线策略：**已定全量**。上线前用 `enabled=false` 部署验证服务连通与降级链路，验证通过后直接 `enabled=true` 全量。`enabled` 开关仍保留，作为线上应急回退到规则客服的手段（非灰度分流用途）。smartlife-ai `/eval/run` 用于上线前质量验证。

---

## 11. 实施阶段（建议）

| 阶段 | 内容 | 产出 |
|------|------|------|
| **M0 契约对齐** | 冻结 §5 接口契约、§3.5 配置、§8 安全约定 | 本文档评审通过 |
| **M1 打通主链路** | smartlife-ai 迁阿里云百炼（OpenAI 兼容模式）；SmartLife 加 `SmartLifeAiClient` + 降级；smartlife-ai 加 SmartLife 回调工具；`/chat` 加 biz_context；先跑通文本回复链路 | 端到端可跑，AI 能查真实订单/券 |
| **M2 结构化卡片 + FAQ 灌库** | smartlife-ai 返回 `structured_data`，SmartLife 映射卡片（已定方案 2）；从 `admin_chat_config` 灌入真实 FAQ | 体验对齐现有卡片 |
| **M3 安全与运维加固** | 内部 token、CORS、Redis 隔离（db 0/1）、监控指标、弱密码整改 | 可上线 |
| **M4 验证与评测** | 用 `/eval/run` + 人工评测验证质量；确认降级链路可靠后全量上线 | 全量放量 |
| **M5（可选）单栈演进** | 若需去 Python 栈，用 Spring AI 逐步替换 smartlife-ai 编排，复用现有 ToolServer | 路线 B |

---

## 12. 风险与待决项

| 项 | 风险/问题 | 缓解 |
|----|----------|------|
| 双栈运维 | 多一个 Python 服务 + Redis/Chroma | 独立部署、监控、降级开关 |
| LLM 延迟 | 秒级响应，比规则客服慢 | read-timeout 给足；规则客服兜底；前端 loading |
| LLM 成本 | 每问多次调用 | 监控 token；缓存查询改写/RAG；限流 |
| 越权 | smartlife-ai 传 userId 查他人数据 | 服务端强制归属校验（§8.3） |
| 卡片体验回退 | M1 纯文本无卡片 | M2 补 `structured_data` 映射 |
| Redis 冲突 | 与秒杀/缓存抢 Redis | 单实例 DB 分区（smartlife-server db 0 / smartlife-ai db 1）；秒杀高峰若压力大再评估拆独立实例 |
| anthropic→百炼 迁移 | 多处调用点改动 | 抽象 `LLMClient` 适配层，集中改；走 OpenAI 兼容协议降低改动量 |
| 前端兼容 | messageType/cardType 依赖 | 保持对外契约不变，改造限于 ChatService 内部 |
| smartlife-ai 记忆与 MySQL 不一致 | 双写不同步 | MySQL 为事实源，smartlife-ai 记忆可重建，接受最终一致 |

---

## 13. 已确认的决策

以下 5 项已拍板，作为后续实施依据：

1. **卡片体验**：采用 **§6.2 方案 2**——smartlife-ai 返回 `structured_data`，SmartLife 映射成 `ChatCardPayload`，保留订单等结构化卡片体验（不走纯文本降级路线）。
2. **大模型**：生成与 embedding **统一走阿里云百炼（DashScope）OpenAI 兼容模式**，用 `openai` SDK 指向 `https://dashscope.aliyuncs.com/compatible-mode/v1`（生成 `qwen-plus`、embedding `text-embedding-v3`，型号名以实际可用为准，见 §7）。
3. **FAQ 数据来源**：使用**已有配置**（`admin_chat_config`），由 SmartLife 灌入 smartlife-ai 知识库，不另行整理文档。
4. **部署形态**：smartlife-ai 的 Redis/Chroma/Prometheus **并入 SmartLife 现有基础设施**（Redis 单实例 DB 分区见 §9.1；部署方式后续统一重写）。
5. **灰度粒度**：**全量开启**（不做按用户/会话来源的灰度，直接全量走 AI 客服，保留规则客服作降级兜底）。

---

> 本文档为设计稿，未改动任何代码。评审通过并确认 §13 后再进入 M1 实施。

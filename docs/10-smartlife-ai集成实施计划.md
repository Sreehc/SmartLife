# SmartLife × smartlife-ai 智能客服集成实施计划

> 本文档是 [09-smartlife-ai集成设计.md](09-smartlife-ai集成设计.md) 的落地执行版。设计文档回答"怎么设计、为什么这么设计"，本文档回答"分几步做、每步做什么、怎么算做完"。
>
> 阶段骨架沿用设计文档 §11 的 M0–M5。每个任务标注：**侧**（server=smartlife-server / ai=smartlife-ai / web=smartlife-web / infra=部署运维）、**涉及文件**、**依赖**、**验收标准**。
>
> 约定：`[ ]` 未开始，`[~]` 进行中，`[x]` 已完成。

> **实施进度（2026-07-04 更新）**：代码已全部落地并通过静态验证——`smartlife-server` 全量 `mvn compile` 通过、`smartlife-ai` 全部 `.py` 语法编译通过。
> `[x]`=已完成并静态验证；`[⏳运行时]`=代码就绪，需真实 DASHSCOPE key + 运行 MySQL/Redis/ChromaDB 才能执行的运行时验证（冒烟/联调/评测/演练）。
> M5 为可选项，非本期。

---

## 0. 实施前必读（贯穿所有阶段的硬约束）

这些是前期讨论已拍板的约束，写代码时任何一步都不能违反。**每个 PR 自查这一节。**

| 编号 | 约束 | 出处 | 违反的后果 |
|------|------|------|-----------|
| C1 | **userId 由 SmartLife 注入、smartlife-ai 全程透传，LLM 不得生成/篡改**；SmartLife 服务端强制校验资源归属 | 设计 §8.3 | 越权查他人订单 |
| C2 | **密钥永不进仓库**：`DASHSCOPE_API_KEY`、内部 token 走环境变量；`.env` / `.env.example.env` 已被 `.gitignore` 忽略 | 设计 §8.7 | 密钥泄露 |
| C3 | **Redis 单实例 DB 分区**：smartlife-server 用 db 0，smartlife-ai 用 db 1（`REDIS_URL=.../1` 已改） | 设计 §9.1 | key 冲突、误 FLUSHDB |
| C4 | **`ChatService` 事务/落库/审计逻辑不动**，只替换"生成回复"那一段 | 设计 §3.2 | 破坏会话事实源 |
| C5 | **降级必须无感**：任何 smartlife-ai 异常都回落规则客服（`ChatHostService`+`FaqToolServer`） | 设计 §2.2 | AI 挂了客服就挂了 |
| C6 | **`call_status` 新增 `DEGRADED` 枚举值**，与现有 `SUCCESS`/`FAILED` 并列，实施时正式纳入，勿当笔误 | 设计 §3.2 | 降级统计失真 |
| C7 | **对外契约不变**：`ChatController` 路由与 `ChatReplyResponse` 结构保持原样，前端无需改 | 设计 §6.1 | 前端回归 |
| C8 | **FAQ 灌库前先清空 collection**：`knowledge_base.py` 仅在 collection 为空时载入默认 6 篇，追加会导致演示文档与真实 FAQ 混检 | 设计 §4.2 + 讨论 | 答非所问 |

---

## M0 — 契约对齐与准备

**目标**：冻结接口契约与配置，准备好双方开发环境和密钥，让 M1 能无阻塞开工。
**产出**：设计文档评审通过；双方本地能各自启动；密钥/token 就位。

### server 侧
- [x] 评审设计文档 §5 接口契约、§3.5 配置、§8 安全约定，冻结字段
- [x] 确认现有 `ChatService.sendMessage` 的事务边界与落库点（C4 基线：读一遍，标出哪段是"生成回复"、哪段是"落库/审计"）
- [x] 确认 `OrderService.detail(userId, orderNo)` 等被复用 Service 的归属校验确实存在（C1 依赖）

### ai 侧
- [⏳运行时] 申请阿里云百炼 `DASHSCOPE_API_KEY`，本地 `.env` 配好（C2：只进本地 `.env`）
- [⏳运行时] 用 `openai` SDK 指向 `https://dashscope.aliyuncs.com/compatible-mode/v1` 跑通一次最小 `chat.completions` 调用，确认 key/端点/模型名可用
- [⏳运行时] 确认 `qwen-plus` 生成、`text-embedding-v3` embedding 两个模型在该账号下可调用（型号名以实际可用为准）

### infra 侧
- [x] 生成一个共享内部 token，双方通过环境变量注入（server 的 `SMARTLIFE_AI_INTERNAL_TOKEN`、ai 的对应变量）
- [x] 约定本地联调的服务地址与端口（server 8080 / ai 8000）

**M0 验收**：设计文档评审签字；ai 侧能用百炼 key 跑通一次裸 LLM 调用；内部 token 双方就位。

---

## M1 — 打通主链路（核心阶段）

**目标**：端到端跑通"用户提问 → SmartLife 调 smartlife-ai → smartlife-ai 回调查真实订单/券 → 返回文本回复 → 落库"，且 smartlife-ai 挂掉能降级。
**产出**：AI 能基于真实业务数据回答；降级链路可用。

> M1 有两条可并行的准备线（server 加客户端 / ai 迁百炼），但**集成联调依赖两者都完成**。建议两侧并行开工，最后合流联调。

### M1-A｜ai 侧：大模型迁移到百炼（先做，风险最高）

> 强烈建议**先抽 `LLMClient` 适配层**再改各调用点，否则 6 处散落改动易漏易不一致（设计 §7.2 建议）。

- [x] 新增 `LLMClient` 适配层：封装 `chat()` 和 `embed()`，内部用 `openai` SDK 指向百炼端点；集中处理消息格式（Anthropic 的顶层 `system` → OpenAI 的 `messages[role=system]`）
- [x] `api/main.py`：`_anthropic_cfg()` → 读 `DASHSCOPE_*`（base_url + api_key + model）
- [x] `core/intent_recognizer.py`：改用 `LLMClient`；**embedding 向量路从哈希兜底换成百炼 `text-embedding-v3`**
- [x] `agents/agent_orchestrator.py`：各 Agent 生成改用 `LLMClient`
- [x] `memory/conversation_memory.py`：记忆摘要、画像提炼改用 `LLMClient`
- [x] `mcp/tool_manager.py`：查询改写、LLM-as-reranker 改用 `LLMClient`
- [x] `evaluation/evaluator.py`：LLM-as-Judge 改用 `LLMClient`
- [x] `requirements.txt`：`anthropic==0.40.0` → `openai==<pin>`（精确锁版本，C2 风格）
- [~] 冒烟：`python -m api.main --cli`——**导入级已在真实依赖下跑通**（用含 fastapi/chromadb/redis 且无 anthropic 的 venv 导入完整 api.main 成功，证明迁移零 anthropic 残留、所有模块可加载）；仅剩「配真实 DASHSCOPE_API_KEY 发一次实际 LLM 请求」需运行时

**M1-A 验收**：全链路无 `anthropic` 依赖残留；意图识别向量路用真实 embedding；CLI 与 `/chat` 均可跑。

> 附加验证（本环境已完成）：用已安装的 openai 2.41.0 SDK 真实导入并实例化 `LLMClient`，确认 `chat.completions.create` / `embeddings.create` 接口契约匹配、`create`/`embed` 均为 async 与调用方 await 一致。裸 LLM 调用（`--cli`）仍需真实 DASHSCOPE_API_KEY + fastapi/chromadb/redis 依赖，属运行时。

### M1-B｜server 侧：新增客户端 + 改造 sendMessage

- [x] 新增包 `com.smartlife.modules.chat.integration`
- [x] `SmartLifeAiClient`（Spring 6 `RestClient`）：`chat(SmartLifeAiChatRequest): SmartLifeAiChatResponse`；connect 1s / read 8s；失败抛 `SmartLifeAiUnavailableException`
- [x] DTO：`SmartLifeAiChatRequest`（message/user_id/conv_id/biz_context）、`SmartLifeAiChatResponse`（对齐 `/chat` 响应）
- [x] `buildAiChatRequest(...)`：由现有 `ChatSessionContext` 转 `biz_context`；`conv_id=sessionId`、`user_id=userId`（C1）
- [x] 改造 `ChatService.sendMessage`：**仅替换生成回复段**（C4）——优先 `smartLifeAiClient.chat(...)`，catch `SmartLifeAiUnavailableException` 回落 `chatHostService.reply(...)`
- [x] `writeToolLog`：成功记 `SUCCESS`、降级记 `DEGRADED`（C6）；`request_payload` 记 message+biz_context，`response_payload` 记完整响应
- [x] 配置项：`application.yml` + `SmartLifeProperties` 加 `smartlife.smartlife-ai.*`（enabled/base-url/internal-token/超时/熔断）
- [x] 单测：smartlife-ai 正常 → 走 AI 分支；smartlife-ai 超时/5xx → 走降级分支且落库正常（C5）【已在 JVM 跑通，SmartLifeAiChatDelegateTest，TEST_EXIT=0】

**M1-B 验收**：`enabled=true` 时走 AI；停掉 ai 服务后请求仍能回复（降级）且 `call_status=DEGRADED`；`enabled=false` 时完全等同今天的规则客服。

### M1-C｜server + ai：内部工具 REST + 回调（联调）

- [x] server：`ChatToolInternalController`，前缀 `/internal/chat-tools`，**绕过 JWT、强制内部 token 校验、限内网**（C1/C2，设计 §8.1-8.2）
- [x] server：先落地 M1 必需的 `order-status` / `coupons` / `merchant` 三个接口，复用现有 Service，统一 `ApiResponse<T>` 包装
- [x] server：内部 token 校验拦截器（对 `/internal/chat-tools/**` 生效）
- [x] ai：`mcp/tool_manager.py` 新增回调工具（httpx 调 server 内部 REST），`user_id` 从 context 透传（C1），保留熔断+fallback
- [x] ai：`ChatRequest` 加 `biz_context` 字段（设计 §5.1）
- [⏳运行时] 联调：问"我的订单到哪了" → ai 意图识别 → 回调 server order-status → 返回真实状态

**M1-C 验收**：端到端问真实订单/券/商户能拿到真实数据；越权测试（传他人 orderNo）被 server 归属校验拦截（C1）。

**M1 总验收**：完整问答链路跑通 + 降级可靠 + 越权被拦，文本回复正确。

---

## M2 — 结构化卡片 + FAQ 灌库

**目标**：恢复订单等结构化卡片体验（方案 2）；知识库灌入真实 FAQ。
**产出**：AI 回复带卡片，体验对齐现有规则客服；FAQ 来自真实运营配置。

### 卡片（方案 2，设计 §6.2）
- [x] ai：`ChatResponse` 增加 `structured_data` 字段，把工具回调拿到的关键业务字段（orderNo/status/verifyCode 等）结构化带回，并透传 `intent`/工具名
- [x] server：`SmartLifeAiChatResponse` 加 `structured_data`；按 `intent` 映射成 `ChatCardPayload`（`ORDER_STATUS` 等），`messageType` 置 `TEXT_WITH_CARD`
- [⏳运行时] web：确认 `ChatSessionPage` 对 `TEXT` 和 `TEXT_WITH_CARD` 两种分支都正常渲染（C7，设计 §6.3）

### FAQ 灌库（设计 §4.2）
- [x] ai：**灌库前清空 knowledge collection**（C8），避免默认 6 篇演示文档与真实 FAQ 混检
- [x] server：初始化脚本/任务，把 `admin_chat_config` 的问答通过 ai 的 `/knowledge/add` 灌入
- [⏳运行时] 约定运营更新 FAQ 后的同步机制（重新推送）
- [x] 补全 M1-C 未做的其余内部接口：`after-sale` / `reviews-summary` / `posts` / `guide-summary` / `rankings`

**M2 验收**：订单类提问返回带 `ORDER_STATUS` 卡片；FAQ 类提问命中真实运营配置内容而非演示文档。

---

## M3 — 安全与运维加固

**目标**：把 M1/M2 中"先跑通"时放宽的安全项收紧到可上线标准。
**产出**：可上线。

- [x] ai：CORS 从 `allow_origins=["*"]` 收紧到只允许 server 来源/内网（设计 §8.5）
- [x] ai：`/chat` 及内部回调加内部 token 校验中间件
- [⏳运行时] infra：smartlife-ai 部署在内网，公网入口只有 server 的 `/api/v1/chat/**`
- [x] infra：Redis 单实例 db 分区落实（C3）；若开密码则两侧连接串统一（设计 §9.1 注意事项）
- [x] infra：整改 `docker-compose`/`.env` 默认弱密码（`smartlifeai123`/`admin`）（设计 §8.7）
- [x] 监控：ai 的 `/monitor` + Prometheus 扩展 token/成本指标；server 侧统计 `DEGRADED` 比例（C6 的用途）
- [⏳运行时] 全量审计确认：AI 回复与工具调用都写 `ai_tool_call_log`（trace_id、请求/响应快照）

**M3 验收**：无公网可直达 ai；无 `*` CORS；无默认弱密码；无密钥入库；降级率/成本有监控面板。

---

## M4 — 验证与全量上线

**目标**：质量验证达标后全量开启（已定全量，非灰度，设计 §10/§13）。
**产出**：全量放量。

- [⏳运行时] ai：`/eval/run` 跑意图识别指标 + LLM-as-Judge 对话质量，达基线
- [⏳运行时] 人工评测：覆盖订单/券/商户/评论/榜单/攻略/FAQ/转人工/越权 各类用例
- [⏳运行时] 降级演练：线上模拟 ai 不可用，确认无感回落规则客服（C5）
- [⏳运行时] `enabled=false` 部署验证服务连通与降级链路 → 通过后 `enabled=true` 全量
- [⏳运行时] 保留 `enabled` 作为应急回退开关（非灰度分流）

**M4 验收**：评测达标 + 降级演练通过 + 全量开启后核心指标（延迟/降级率/成本）在预期内。

---

## M5 — 单栈演进（可选，非本期）— ❌ 已决定不做（保留双栈）

**目标**：若"去 Python 栈"成为硬约束，用 Spring AI 在 Java 侧重写编排，复用现有 ToolServer（路线 B）。
**触发条件**：双栈运维成本被判定不可接受时才启动；否则不做。

- [ ] 评估 Spring AI 对多 Agent/RAG/记忆/评测的覆盖度
- [ ] 逐能力迁移，复用现有 ToolServer（它们本就连真实数据）
- [ ] 灰度对比 Java 编排与 Python 编排效果后再切换

---

## 阶段依赖总览

```
M0 契约对齐
   │
   ├─ M1-A (ai 迁百炼) ─┐
   │                     ├─ M1-C 联调 ─ M1 完成
   └─ M1-B (server 客户端)┘
                         │
                    M2 卡片+FAQ
                         │
                    M3 安全加固
                         │
                    M4 验证+全量
                         │
                    M5 (可选)
```

关键路径：M0 → M1（A/B 并行 + C 联调）→ M2 → M3 → M4。M5 视需要启动。

---

## 风险登记（承接设计 §12，标注应对阶段）

| 风险 | 应对 | 归属阶段 |
|------|------|---------|
| LLM 迁移多点改动易漏 | 先抽 `LLMClient` 适配层 | M1-A |
| `sendMessage` 改造破坏事务 | 只换生成段，单测覆盖降级（C4/C5） | M1-B |
| 越权查他人数据 | userId 透传 + 服务端归属校验（C1） | M1-C |
| FAQ 混检 | 灌库前清空 collection（C8） | M2 |
| 密钥泄露 | 环境变量 + .gitignore（C2） | 全程 |
| Redis key 冲突 | db 0/1 分区（C3） | M3 |
| LLM 延迟/成本 | read-timeout 给足 + 监控 + 规则兜底 | M3/M4 |

---

> 本文档为实施计划，未改动任何业务代码。M0 评审通过后进入 M1。

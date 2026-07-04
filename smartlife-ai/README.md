# SmartLife AI（smartlife-ai）

SmartLife 的智能客服 AI 服务，基于 LLM 的多 Agent 编排。作为独立微服务，被 `smartlife-server` 通过 HTTP 调用，为用户提供对话式客服能力（订单、优惠券、商户、评论、售后、榜单、内容推荐等）。

主链路：`记忆读取 → RAG 知识检索 → 意图识别 → Agent 路由 → 执行 → 记忆写入 → 异步更新用户画像`。全链路强调真实可跑 + 降级兜底：外部依赖缺失时自动降级，不中断服务。

## 技术栈

- Python 3.9+ / FastAPI + Uvicorn + Pydantic 2
- LLM：**阿里云百炼（DashScope，OpenAI 兼容模式）**，用 `openai` SDK 指向 compatible-mode 端点（生成 `qwen-plus`、embedding `text-embedding-v3`，型号可调）
- 存储：Redis（工作记忆，**使用 db 1**）+ ChromaDB（情景记忆 / 用户画像 / RAG 知识库）
- 监控：Prometheus（可选）

> LLM 迁移说明：本服务原基于 anthropic SDK，正迁移到百炼 OpenAI 兼容模式，详见 `../docs/09-smartlife-ai集成设计.md` §7。

## 核心模块

- `api/`：FastAPI 入口，定义 `/chat`、`/health`、`/monitor`、`/metrics`、`/search`、`/knowledge/*`、`/eval/run` 路由
- `agents/`：多 Agent 路由与编排（通用 / 技术 / 账单 / 人工升级），按成功率+延迟打分选最优，支持复合问题并行派发
- `core/`：意图识别，LLM 语义 + Embedding 向量 + 关键词三路融合投票
- `memory/`：三级记忆（Redis 工作记忆 + ChromaDB 情景记忆 + 用户画像），满阈值自动 LLM 摘要压缩
- `mcp/`：工具管理框架（查询改写、LLM 重排、熔断器、TTL 缓存、降级）+ 基于 ChromaDB 的 RAG 知识库
- `monitor/`：在线表现监控，Z-score 异常检测 + 路由反馈闭环
- `evaluation/`：端到端评测（意图 P/R/F1 + LLM-as-Judge 对话质量 + 回归检测）

## 环境变量

配置见 `.env`（参考 `.env.example`）。关键项：

- `DASHSCOPE_API_KEY`：阿里云百炼 API key（迁移完成后）
- `REDIS_URL`：Redis 连接，**指向 db 1**（如 `redis://localhost:6379/1`）
- `CHROMA_HOST` / `CHROMA_PORT`：ChromaDB 服务地址；连不上时降级本地 PersistentClient
- `API_HOST` / `API_PORT`：默认 `0.0.0.0:8000`
- `PROMETHEUS_PORT`：设置后启用 Prometheus 指标导出

> `.env` 含真实密钥，切勿提交（已在根 `.gitignore` 排除）。

## 本地运行

```bash
python -m venv .venv && source .venv/bin/activate
pip install -r requirements.txt
# 配置 .env 后启动
uvicorn api.main:app --reload      # 或 python -m api.main
python -m api.main --cli           # 交互式 CLI 调试
```

## 与 SmartLife 的集成

- `smartlife-server` 通过 `POST /chat` 调用本服务（携带内部 token + 业务上下文 `biz_context`）
- 本服务需要真实业务数据（订单/券/商户）时，**回调 `smartlife-server` 的内部 REST 接口**（`/internal/chat-tools/**`），不直连数据库
- `user_id` = SmartLife 的 `userId`，`conv_id` = SmartLife 的 `sessionId`，跨系统身份与记忆一致
- MySQL（在 `smartlife-server`）是会话/消息/审计的事实源；本服务的 Redis/Chroma 记忆是可重建的加速层
- 安全：仅内网可达，CORS 收紧，`user_id` 由上游注入、不允许 LLM 生成（防越权）

完整集成设计、接口契约、迁移与安全约定见 `../docs/09-smartlife-ai集成设计.md`。

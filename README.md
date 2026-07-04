# SmartLife

本地生活消费平台 —— 覆盖「找店、比店、看内容、看地图、发帖、领券、下单、核销、评价、AI 咨询」的完整消费决策闭环，并在点评核心体验之上叠加内容社区、榜单体系、成长激励、优惠券秒杀与 AI 智能客服。

服务三类角色：C 端用户（消费 / 发帖 / 互动 / 咨询）、B 端商家（商户维护 / 活动 / 核销 / 评价）、平台运营（用户 / 内容 / 榜单 / 客服治理）。

## 项目结构

本项目由三个模块组成，统一 `smartlife-` 前缀，通过 HTTP 协作：

| 模块 | 技术栈 | 职责 | 默认端口 |
|------|--------|------|----------|
| [`smartlife-server`](./smartlife-server) | Java 17 + Spring Boot 3.4 + MyBatis + MySQL | 全站业务后端（用户/商户/内容/交易/秒杀/客服编排） | 8080 |
| [`smartlife-web`](./smartlife-web) | React 19 + TypeScript + Vite + pnpm | C 端移动 Web + 商家/运营后台 | 5173 |
| [`smartlife-ai`](./smartlife-ai) | Python + FastAPI + 阿里云百炼 | LLM 智能客服（多 Agent / RAG / 记忆 / 监控评测） | 8000 |
| [`sql`](./sql) | MySQL DDL/DML | 数据库初始化脚本 | — |
| [`docs`](./docs) | Markdown | 需求、设计、接口、集成文档 | — |

## 模块协作

```
              smartlife-web  (React)
                    │  /api/v1/**  (JWT)
                    ▼
             smartlife-server (Spring Boot)  ── MySQL / Redis(db0) / RabbitMQ
                    │  /chat  (内部 token)          事实源：会话/消息/审计
                    ▼
              smartlife-ai   (FastAPI)  ── Redis(db1) / ChromaDB
                    │  工具回调 (内部 token)         AI 记忆 / RAG 知识库
                    ▼
        smartlife-server /internal/chat-tools/**  ── 真实订单/券/商户数据
```

智能客服采用「AI 大脑 + 真实业务工具数据」的独立微服务架构：`smartlife-server` 编排会话并落库，真正的对话智能交给 `smartlife-ai`；后者需要业务数据时回调 `smartlife-server` 的内部接口。`smartlife-ai` 不可用时自动回落到 server 内置的规则客服，对用户无感知。详见 [docs/09-smartlife-ai集成设计.md](./docs/09-smartlife-ai集成设计.md)。

### 共享基础设施

- **MySQL**：`smartlife-server` 的唯一业务事实源（含客服会话/消息/工具调用审计三张表）。
- **Redis**：单实例、按 database index 分区 —— `db 0` 给 server（二级缓存 + 秒杀 Lua），`db 1` 给 ai（对话工作记忆）。
- **RabbitMQ**：秒杀异步下单。
- **ChromaDB**：`smartlife-ai` 的向量库（情景记忆 / 用户画像 / RAG 知识库）。

## 快速开始

各模块的构建与运行方式见其目录下的 README：

- 后端：[`smartlife-server/README.md`](./smartlife-server/README.md) —— `./mvnw spring-boot:run`
- 前端：[`smartlife-web/README.md`](./smartlife-web/README.md) —— `pnpm install && pnpm dev`
- AI 服务：[`smartlife-ai`](./smartlife-ai) —— `pip install -r requirements.txt && python -m api.main`
- 数据库：执行 [`sql/init.sql`](./sql) 建表、`sql/initdata.sql` 灌初始数据

> 统一的一键部署编排（Docker Compose，含 MySQL / Redis / RabbitMQ / ChromaDB / 三个模块）待后续补充。

## 文档

完整文档见 [`docs/`](./docs)：项目说明、PRD、系统设计、数据库设计、接口文档、AI 客服设计、阶段总结、以及 smartlife-ai 集成设计。

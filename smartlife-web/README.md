# SmartLife Web（前端）

`smartlife-web/` 是 SmartLife 前端单仓根目录（pnpm workspace）。

## 目录

- `apps/mobile-web`：C 端移动优先 Web 应用（主力应用，页面最全）
- `apps/admin`：商家端 / 运营后台
- `packages/api`：请求层、接口 SDK、Query Key
- `packages/types`：共享通用类型与状态枚举
- `packages/ui`：设计 token 与基础 UI 组件
- `packages/utils`：环境、存储与通用工具

## 约定

- 统一使用 `pnpm workspace`
- 共享包统一使用 `@smartlife/*` 命名
- `apps/*` 只承载各自应用路由和 Provider 装配；共享请求、类型、基础 UI 必须走 `packages/*`
- `packages/api` 负责请求层、Query Key 和接口 SDK
- `packages/types` 负责接口文档公共类型、响应结构和状态枚举
- `packages/ui` 负责 design token、布局和基础通用组件
- `packages/utils` 只承载环境、存储和纯工具函数
- 公共模型采用混合策略：已在接口文档中语义明确的字段固化强类型，未稳定扩展位保留宽松结构

## 环境变量

- 复制 `.env.example` 后按需设置 `VITE_API_BASE_URL`
- `VITE_API_TIMEOUT` 用于统一请求超时，默认 `10000`
- `VITE_MAP_VENDOR` 当前固定建议为 `amap`
- `VITE_AMAP_KEY` 可选；未配置时地图页会进入可运行的无 key 降级态，不会白屏

## 常用命令

- 安装依赖：`pnpm install`
- 启动 C 端：`pnpm dev:mobile`
- 启动后台端：`pnpm dev:admin`
- 类型检查：`pnpm typecheck`
- 构建：`pnpm build`
- Lint：`pnpm lint`

## 相关文档

- 完整文档在仓库根 `docs/`（PRD、系统设计、接口文档、数据库设计等）
- 后端 API 契约见 `docs/05-接口文档.md`，所有接口走 `/api/v1` 前缀
- 与 AI 客服（`smartlife-ai`）的集成设计见 `docs/09-smartlife-ai集成设计.md`

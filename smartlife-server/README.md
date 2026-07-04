# smartlife-server

SmartLife 的后端服务，单体 Spring Boot 应用，承载本地生活消费平台的全部业务 API。

- 技术栈：Java 17 + Spring Boot 3.4.5 + Maven
- 持久层：MyBatis（XML mapper）+ MySQL
- 缓存：Caffeine（本地）+ Redis（跨实例，使用 db 0）
- 消息队列：RabbitMQ（秒杀异步下单）
- 鉴权：自研 JWT（jjwt）+ 拦截器 + 参数解析器（未用 Spring Security）
- 邮件：邮箱验证码登录（Spring Mail）

对外接口统一走 `/api/v1` 前缀，健康检查为 `GET /api/v1/health`。

## 业务范围

已实现首版闭环，覆盖 20 个业务模块、23 个 controller：

- 用户与认证（`auth`、`user`）：邮箱验证码登录、JWT/refresh token
- 城市与 LBS、地图（`lbs`、`map`）：热门城市、商圈、地图 POI
- 首页与搜索（`home`、`search`）：频道、品类宫格、内容流、搜索联想
- 商户（`merchant`）：列表、详情、评论、评论摘要
- 内容社区（`content`）：图文/短视频/攻略笔记、点赞、收藏、评论、打卡
- 榜单与创作者（`ranking`、`creator`）：城市/品类榜单、达人主页、关注
- 交易（`coupon`、`order`、`flashsale`）：领券、下单、模拟支付、售后、秒杀
- 消息、我的、成长（`message`、`profile`）
- AI 智能客服（`chat`）：进程内 MCP 架构（Host + ToolServer），规划接入 smartlife-ai
- 商家端与运营后台（`merchantadmin`、`admin`）
- 媒体上传（`media`）

## 目录与分层

- `common`：统一响应 `ApiResponse`、错误码 `ErrorCode`、通用注解
- `config`：Spring 配置与属性绑定（RabbitMQ、WebMvc、`SmartLifeProperties`）
- `infrastructure`：`security`（JWT 鉴权）、`web`（全局异常处理）
- `modules/*`：按业务域垂直切分，每个模块内部分层：
  - `controller`：HTTP 路由、参数绑定、响应组装
  - `service`：业务编排与领域规则
  - `mapper`：MyBatis 持久层访问
  - `entity`：数据库实体
  - `dto`：请求/响应对象

## 配置

- 默认配置：`src/main/resources/application.yml`
- 本地覆盖：`src/main/resources/application-local.yml`（参考 `.example` 模板，放真实密钥）
- 数据库脚本：仓库根目录 `sql/init.sql`（建表）、`sql/initdata.sql`（初始化数据）

## 常用命令

- 启动服务：`./mvnw spring-boot:run`
- 运行测试：`./mvnw test`
- 健康检查：`curl http://127.0.0.1:8080/api/v1/health`

## 相关

- AI 客服集成方案见根目录 `docs/09-smartlife-ai集成设计.md`
- 与 smartlife-ai 的协作、Redis db 分区（server 用 db 0）见根 `README.md`

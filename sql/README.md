# SmartLife SQL

`sql/` 目录已经收敛为两个可直接执行的脚本：

- `init.sql`：完整建库建表脚本，已合并历史 schema 和 migration 结构变更
- `initdata.sql`：完整初始化数据脚本，已合并历史 seed 和 migration 数据

## 执行顺序

1. `mysql -u root -p < sql/init.sql`
2. `mysql -u root -p smartlife < sql/initdata.sql`

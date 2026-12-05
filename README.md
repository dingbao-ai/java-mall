# Java Mall — 现代开源 Java 企业级电商系统

> 基于 **JDK 21（虚拟线程） + Spring Boot 3.4 + MyBatis-Plus + Flyway + PostgreSQL (pgvector) + Redis** 构建的模块化单体开源电商平台。

- **在线演示站点**：[https://javamall.cc.cd](https://javamall.cc.cd)
- **开发者 API 参考门户**：[https://javamall.cc.cd/docs](https://javamall.cc.cd/docs)（标准 OpenAPI 3.0 规范：[openapi.json](https://javamall.cc.cd/openapi.json)）
- **架构与业务设计文档**：[docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)

## 首发演示商品目录（Apple 2026 全系首发）

系统内置 Flyway 迁移脚本（`V1__init_schema.sql`、`V2__seed_apple_2026_catalog.sql`），启动后自动初始化 **7 大类目、29 款 Apple 2026 在售主力产品、70 个多规格 SKU**（涵盖 iPhone Duo、iPhone 18 Pro / Pro Max、iPhone Air、MacBook Pro M6 / PROLED XDR、MacBook Air M5、MacBook Neo、Mac mini / iMac / Mac Studio / Studio Display、iPad Pro M5 / Air M4 / mini、Apple Watch Ultra 4 / Series 12 / SE 3、Apple Vision Pro M5、AirPods Max 2 / Pro 3 / AirPods 5、HomePod mini 2 及官方配件）。

- **统一定价策略**：全部 SKU 展示与交易售价均在官方指导价基础上精确上浮 **`+10%`**（服务端以「分」为单位精确计算，并支持后台一键调价）。
- **默认演示账号**：
  - 买家体验账号：`demo` / `Demo@2026`
  - 商家管理后台：`admin`（生产环境密码仅通过私有环境变量 `MALL_ADMIN_PASSWORD` 注入，严禁硬编码）

## 核心特性（Phase 1 已完整落地）

- **模块化多工程架构**：`mall-common`（通用组件/算价/幂等 Token）、`mall-module-product`（商品 SPU/SKU/原子库存）、`mall-module-trade`（会员/购物车/优惠券/订单/模拟支付/售后）、`mall-server`（启动入口/静态商城前端/Flyway/OpenAPI）
- **生产级商品模型**：类目 / SPU & SKU 分离、JSONB 规格属性、下单商品快照冻结
- **高并发防超卖库存**：总库存 / 锁定库存 / 可售库存三态模型，原子 SQL 锁库、30 分钟未支付自动关单释放库存、支付成功实扣幂等流水
- **零信任算价与优惠分摊**：前端仅传 SKU 与数量，后端权威重算价格并签发一次性 `confirmToken`；满减券按 SKU 金额比例精确分摊到分（含尾差兜底），支撑售后退款
- **完整交易闭环**：浏览选规格 → 领券 → 购物袋 → 确认订单 → 模拟收银台支付 → 商家发货 → 确认收货 / 退款售后 / 再来一单
- **极简画廊风前端 + 内置管理后台**：单文件零构建依赖静态前端（响应式桌面/移动端），集成商品陈列、规格选择弹窗、购物袋抽屉、结算与收银台、订单/售后中心及管理员发货/退款审核/改价控制台

## 快速开始

### 1. 启动 PostgreSQL 与 Redis

```bash
cp .env.example .env
docker compose up -d
```

### 2. 本地编译运行（需 JDK 21 + Maven 3.9+）

```bash
# 运行单元测试并打包
mvn clean test package

# 启动服务（会自动执行 Flyway 建表并导入 Apple 2026 商品数据）
java -Xms128m -Xmx384m -jar mall-server/target/mall-server-1.0.0.jar
```

启动后访问 `http://127.0.0.1:8080`，开发者 API 门户位于 `http://127.0.0.1:8080/docs`（OpenAPI 3.0 JSON：`/openapi.json`）。

### 3. Docker 构建镜像

```bash
docker build -t java-mall:latest .
```

## 安全与隐私说明

本项目仓库仅包含开源代码与通用示例配置（`.env.example`）。所有生产环境的真实密码、密钥与基础设施配置均应通过外部环境变量或独立私有目录注入，**严禁提交到版本库**。

## License

Apache License 2.0

# Java Mall — 现代开源 Java 企业级电商系统

> 基于 **JDK 21 + Spring Boot 3 + MyBatis-Plus + PostgreSQL (pgvector) + Redis + Vue 3** 构建的模块化单体（可平滑演进微服务）开源电商平台。

- **在线演示站点**：[https://javamall.cc.cd](https://javamall.cc.cd)
- **架构与业务设计文档**：[docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)

## 核心特性规划

- **生产级商品模型**：类目 / 品牌 / 属性模板 / SPU & SKU 分离，支持商品快照冻结
- **高并发防超卖库存**：总库存 / 锁定库存 / 可售库存三态模型，下单锁库、超时自动释放、实扣幂等流水
- **统一营销算价引擎**：优惠券、满减活动、精确到分的 SKU 优惠分摊（含尾差兜底），完整支撑部分退款
- **三层订单与状态机**：交易主单（Trade）→ 履约订单（Order）→ 订单明细快照（OrderItem）
- **支付与售后闭环**：多渠道支付策略抽象（内置演示 Mock / 支付宝 / 微信支付）、回调幂等与逆向退款
- **AI 智能电商（Spring AI）**：兼容 OpenAI / DeepSeek / 通义千问等协议，支持语义混合搜索、AI 导购与商品上架助手
- **双环境 Profile**：支持 `prod` 生产模式与 `demo-lite` 轻量容器模式一键切换

## 快速开始（Docker Compose）

```bash
# 1. 复制环境变量模板并按需修改本地密码
cp .env.example .env

# 2. 启动基础中间件（PostgreSQL + pgvector、Redis）
docker compose up -d

# 3. 后端启动（后续模块代码就绪后）
# mvn spring-boot:run -pl mall-server
```

## 安全与隐私说明

本项目仓库仅包含开源代码与通用示例配置（`.env.example`）。所有生产环境的真实密码、密钥与基础设施配置均应通过外部环境变量或独立私有目录注入，**严禁提交到版本库**。

## License

Apache License 2.0

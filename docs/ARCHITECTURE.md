# Java 企业级电商商城调研报告与系统架构设计文档

> **文档定位**：本文档旨在回答“一个真正可落地的生产级电商商城应该长什么样”，并作为后续自研 **Java 版电商系统** 的顶层业务蓝图与技术设计基线。

---

## 1. 行业与生态调研：什么是“真正的”电商商城？

### 1.1 标杆电商业务模式拆解

淘宝、京东、拼多多之所以形态不同，本质上是因为**业务模式（商业角色关系）**和**履约深度**不同，直接决定了底层系统的复杂度边界：

| 维度 | 淘宝 / 天猫（平台型 B2B2C / C2C） | 京东（自营 B2C + POP 多商户混合） | 品牌独立站 / 严选（自营 B2C / DTC） |
| :--- | :--- | :--- | :--- |
| **核心卖方角色** | 海量第三方商家入驻 | 平台自营采销 + 第三方商家 | 单一品牌 / 平台自营 |
| **商品组织侧重** | 偏 **SPU 维度** 展示，强调非标品、店铺风格与个性化推荐 | 偏 **SKU 维度** 展示，强调标品、规格参数标准化与自营仓配 | 精选 SPU/SKU，强调专题、内容种草与会员复购 |
| **库存与履约** | 商家各自发货，平台主要做订单路由与物流追踪 | 强耦合 **WMS（仓储）/ TMS（物流）/ 采销供应链**，支持按收货地址匹配区域分仓库存 | 单仓或少量仓库，发货流程清晰，易于对接第三方 ERP/快递 |
| **交易与结算** | 涉及**跨店凑单、按店铺拆单、平台抽佣、保证金与 T+N 商户分账** | 自营仓配拆单 + POP 商家拆单，资金流更复杂 | 资金直收，无复杂商户清分与佣金结算 |
| **自研落地建议** | 复杂度最高，适合作为远期平台化目标 | 供应链过重，非物流企业不必自建 WMS | **最适合作为 V1/V2 落地基线，架构预留 `shop_id` 支持平滑演进到多商户** |

---

### 1.2 现有主流标杆产品盘点与“可模仿功能库”

除了底层架构，一个好用的电商网站在**导购体验、转化机制、营销玩法、会员复购和履约细节**上都有大量经过市场验证的成熟设计。下面盘点国内及国际 **8 类代表性电商产品**，拆解它们最值得直接模仿的招牌功能。

#### 1.2.1 主流标杆产品矩阵

| 标杆产品 | 产品定位 | 核心体验优势 | 最值得模仿的招牌功能 | 模仿性价比 |
| :--- | :--- | :--- | :--- | :--- |
| **淘宝 / 天猫** | 综合平台型电商 | 生态最全、导购与凑单转化极强 | 智能凑单提示、交易快照、问大家、带图追评筛选、足迹与猜你喜欢 | ★★★★★ |
| **京东** | 标品自营 + POP | 参数标准、搜索筛选极准、履约与售后强信任 | 多维规格聚合筛选、商品参数 PK 对比、一键价保、PLUS 会员年卡、电子发票、到货时效预估 | ★★★★★ |
| **拼多多** | 社交裂变 + 低价转化 | 极短下单路径、强紧迫感促销 | 2人/多人拼团、限时秒杀进度条、跳过购物车“立即购买”、签到领券/金币、信用极速退款 | ★★★★☆ |
| **小米有品 / 网易严选** | 精选自营 B2C | UI 干净高级、专题策划与内容感强（**最适合自研 B2C 参考原型**） | 首页积木式拖拽装修 CMS、定金+尾款预售/众筹、场景专题页、服务保障标签栏 | ★★★★★ |
| **山姆 / 盒马** | 会员制 + 即时零售 | 高频复购、履约形态丰富 | 常购清单与“一键再次购买”、组合搭配购（套餐立减）、快递配送 + 到店自提双履约 | ★★★★☆ |
| **得物** | 垂直潮流 + 社区电商 | 社区种草强、价格透明 | 降价提醒（价格订阅）、买家秀社区挂商品卡片（UGC 种草）、现货/预售同页区分报价 | ★★★☆☆ |
| **Amazon** | 全球综合电商鼻祖 | 购物体验克制高效、复购工具极致 | 购物车“稍后再买（Save for later）”、多分组心愿单、买了还买（关联推荐）、周期购订阅 | ★★★★☆ |
| **Shopify / 有赞** | 商业 SaaS 商城 | 商家增长与私域变现工具成熟 | 弃购自动召回、分销推广返佣、礼品卡/兑换码、会员储值卡 | ★★★★☆ |

#### 1.2.2 按业务场景拆解：可直接落地的模仿功能清单

以下将上述产品的精华功能转化为**可直接排期开发的 Feature Backlog**，并明确每个功能在 Java 后端的落地要点：

| 业务场景 | 模仿功能名称 | 参考标杆 | 核心用户玩法 / 交互亮点 | Java 后端实现要点 | 建议阶段 |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **导购与搜索** | **多维规格聚合筛选 + 联想补全** | 京东 / 淘宝 | 搜索“手机”后，动态展示关联品牌、价格区间、屏幕/内存筛选项与拼音纠错 | Elasticsearch `aggs` 聚合查询 + Completion Suggester | Phase 2 |
| **导购与搜索** | **首页积木式可视化装修（CMS）** | 小米有品 / 有赞 | 后台拖拽配置轮播图、金刚区图标、魔方图、秒杀楼层、商品推荐流，随时发布生效 | `cms_page_template` 存组件 JSON Schema + Redis 缓存，前端按组件类型动态渲染 | Phase 2 |
| **导购与搜索** | **商品参数 PK 对比栏** | 京东 | 列表/详情页点击“加入对比”，悬浮对比栏支持 2~4 款同类商品参数逐项比对并高亮差异 | 前端缓存对比 `spuIds`，后端批量聚合 `pms_spu_attr_value` 返回结构化矩阵 | Phase 2 |
| **导购与搜索** | **服务保障标签 + 交易快照** | 严选 / 淘宝 | 详情页展示“7天无理由/假一赔十/满99包邮”；订单详情可永久查看下单瞬间的商品图文快照 | SPU 关联服务标签字典；下单时把商品关键图文与规格 JSON 冻结写入 `oms_order_item` | Phase 1 |
| **转化与购物车** | **跳过购物车“立即购买”** | 拼多多 / 抖音 | 详情页点“立即购买”直接弹 SKU 规格层，一步进结算页，降低跳失率 | 结算试算接口 `POST /orders/preview` 同时支持 `cartItemIds` 和直购 `[{skuId, qty}]` 两种入参 | Phase 1 |
| **转化与购物车** | **最优券自动推荐 + 智能凑单** | 淘宝 / 京东 | 购物车与结算页自动帮用户算出最省钱的优惠券组合，并提示“再凑 ¥23.5 可享满 200 减 30” | 营销算价引擎内置贪心/背包最优匹配算法；提供凑单推荐查询（按差额区间查 ES 同活动商品） | Phase 2 |
| **转化与购物车** | **购物车“稍后再买”与失效分组** | Amazon / 淘宝 | 不想本次结算的商品一键移入“稍后再买”；下架或无货商品自动沉底归入“失效宝贝”并支持一键清理 | 购物车项增加 `list_type(ACTIVE/SAVED)` 状态，实时校验 SKU 上架与库存态 | Phase 2 |
| **转化与购物车** | **降价提醒 & 到货通知** | 得物 / 京东 | 缺货 SKU 支持“到货提醒”；收藏商品可设期望价，降价自动推通知 | 订阅表 `ums_sku_subscribe`；库存补货或调价事件发 RocketMQ，异步匹配订阅用户推送 | Phase 2 |
| **促销与增长** | **限时整点秒杀专场** | 拼多多 / 京东 | 分场次（10:00 / 14:00 / 20:00）展示倒计时、抢购进度条与每人限购件数 | 活动表 + Redis 独立秒杀库存预热 + Lua 原子扣减限购 + MQ 异步建单 | Phase 3 |
| **促销与增长** | **2人拼团（含超时兜底）** | 拼多多 | 买家开团生成拼团 ID 分享好友，成团后统一发货；超时未满自动原路退款或运营配置虚拟成团 | `mkt_group_buy_record` 记录团状态与过期延时消息，成团事件驱动订单状态由“待成团”转“待发货” | Phase 3 |
| **促销与增长** | **组合搭配购（套餐立减）** | 山姆 / 天猫 | 商品详情页展示“推荐套餐：主品+配件立省 ¥50”，一键整套加购或下单 | 组合 SKU 套餐配置表，算价引擎识别套餐内全量 SKU 齐套后触发组合立减并按比例分摊 | Phase 2 |
| **促销与增长** | **定金 + 尾款预售（定金膨胀）** | 天猫 / 小米有品 | 先付 ¥50 定金锁名额（可抵 ¥100），到达尾款期后再付尾款发货 | 订单支持两笔关联 `pay_record`（阶段 1 定金 / 阶段 2 尾款）+ 两段式超时状态流转 | Phase 3 |
| **会员与复购** | **一键再次购买 & 常购清单** | 山姆 / 京东 | 历史订单页点击“再次购买”，自动校验当前库存与最新价并批量加入购物车 | 读取历史 `oms_order_item` 的 `skuId/qty`，过滤下架/无货项后批量写入购物车并提示变更 | Phase 1 |
| **会员与复购** | **签到领积分/券 + 付费会员卡** | 京东 PLUS / 拼多多 | 每日签到领积分（抵现/兑券）；开通年卡享会员专享价、每月领运费券与高倍积分 | Redis BitMap 记录用户按月签到；`ums_member_vip` + 定时任务按月发放会员权益券 | Phase 2 / 3 |
| **会员与复购** | **评价体系（晒图/追评/按规格筛选）** | 淘宝 / 京东 | 支持星级评分、传图/视频、收货 N 天后追评、按“有图/好评/差评/某颜色规格”筛选，支持“问大家” | `pms_comment` 关联 `order_item_id`（一人一单防刷评）+ 冗余 `sku_spec_json` 支持规格筛选 | Phase 2 |
| **会员与复购** | **弃购召回 + 礼品卡 / 分销返佣** | Shopify / 有赞 | 加购未付款超时推提醒券；支持礼品卡密充值；分享专属链接下单过售后期自动分佣 | MQ 延迟检查未转化购物车；卡密批次表；推广归因绑定 + 订单完成后结算佣金账本 | Phase 3 |
| **履约与售后** | **一键价保（价格保护）** | 京东 | 下单后 7~15 天内若同 SKU 官方降价，用户点“申请价保”系统自动算差价并原路退回差额 | 对比 `order_item` 实付单价与当前同活动到手价，校验价保规则通过后自动创建部分退款单 | Phase 3 |
| **履约与售后** | **物流轨迹实时追踪 + 电子发票** | 京东 / 淘宝 | 订单页内嵌物流地图/时间轴；支持维护企业/个人发票抬头，订单完成后一键开具电子发票 | 对接快递100/菜鸟查询 API 并缓存轨迹（防高频调收费接口）；发票抬头表 + 开票工单状态 | Phase 2 |
| **履约与售后** | **快递配送 + 到店自提（核销码）** | 盒马 / 瑞幸 | 下单选“到店自提”免运费，支付后生成 6 位核销码/二维码，到店扫码完成履约 | 订单增加 `delivery_type(EXPRESS/SELF_PICKUP)` 与 `pickup_code`，核销接口直接流转至已收货 | Phase 3 |

> [!TIP]
> **产品原型模仿建议**：如果你希望做出来的商城**既好看、又不至于初期功能爆炸**，最推荐的组合是：
> - **视觉与页面结构**模仿 **小米有品 / 网易严选**（简洁高级、模块清晰、B2C 自营感极强）；
> - **搜索筛选与商品详情**模仿 **京东**（SKU 切换、多维筛选、参数对比、服务保障）；
> - **购物车与促销体验**模仿 **淘宝 + Amazon**（最优券自动匹配、凑单提示、稍后再买、交易快照）。

---

### 1.3 “玩具商城”与“真实生产级商城”的本质差距

市面上很多入门级 Demo 也能实现“加购物车 → 下单 → 改状态”，但离真正的商业商城往往差在以下 **8 个核心工程与业务分水岭**：

| 维度 | 玩具级 / 教学 Demo | 真实生产级电商商城 |
| :--- | :--- | :--- |
| **商品建模** | 一张 `product` 表存价格和库存，规格写死或字符串拼接 | **类目 + 品牌 + 属性模板 + SPU + SKU** 分离；前台展示类目与后台管理类目解耦 |
| **库存防超卖** | 先 `SELECT stock` 再 `UPDATE`，并发下必然超卖 | 区分**实物库存 / 可售库存 / 锁定库存**；下单锁库 + 支付实扣 + 超时回滚；DB 乐观条件更新 + Redis Lua 秒杀预扣 |
| **促销与算价** | 在下单代码里写一堆 `if/else` 扣减总价 | **独立算价引擎**封装复杂规则（互斥/叠加）；优惠金额**精确分摊到每个 SKU 订单项**并处理分厘尾差，保障部分退货金额准确 |
| **订单建模** | 单表存订单，改商品价格后历史订单跟着变 | **交易单（支付维度）→ 订单（履约/店铺维度）→ 订单项（SKU 售后维度）**三层模型 + 完整**商品/地址/优惠快照** + 严格状态机 |
| **支付与资金** | 点击“支付按钮”直接把订单改成已支付 | 统一支付中心抽象多渠道（支付宝/微信等）；**异步回调验签 + 幂等处理 + 主动查单补偿 + T+1 对账单核对** |
| **逆向售后** | 只有一个“取消订单”按钮 | 支持**仅退款、退货退款、部分退款、换货**；关联实付分摊金额、退货物流单号、库存回滚与优惠券返还策略 |
| **搜索与导购** | MySQL `LIKE '%关键词%'` 全表扫描 | **Elasticsearch** 中文分词（IK）、多维属性聚合筛选（品牌/价格区间/规格）、按销量/综合权重排序与高亮 |
| **高并发与安全** | 明文传价格、无幂等、无防刷 | 前端传参零信任（后端重新算价）、下单防重令牌（Idempotency Token）、多级缓存防击穿、限流熔断与越权校验 |

---

### 1.4 开源 / 半开源电商生态全景调研（Java 与跨语言标杆）

除了淘宝、京东等闭源商业平台，开源社区已经沉淀了大量可直接参考源码、数据库表设计与后台交互的优秀商城系统。以下按 **Java 生态主力项目** 和 **国际跨语言架构标杆** 两类全面梳理。

#### 1.4.1 国内 & 国际主流 Java 开源 / 半开源商城

| 项目名称 | 开源属性 / 协议 | 业务模式 | 核心技术栈 | 代表性可模仿功能与亮点 | 局限 / 注意点 |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **[macrozheng/mall](https://github.com/macrozheng/mall)** & **mall-swarm** | 全开源（Apache-2.0） | B2C 单商户 | Spring Boot 3 / Spring Cloud Alibaba、MyBatis、Sa-Token、ES、Redis、RabbitMQ、MongoDB | **Java 生态最具影响力的学习/工程标杆**；单体与微服务双形态，数据库表设计规范（`pms`/`oms`/`sms`/`ums`/`cms` 分域命名极具参考价值） | 业务偏向基础自营闭环，缺少多商户分账、复杂优惠分摊与完整逆向售后 |
| **[Lilishop (PickMall)](https://github.com/lilishop/lilishop)** | 全开源（Apache-2.0） | B2B2C 多商户 | Java 21、Spring Boot 4、MyBatis-Plus、RocketMQ、ES、Redis、Vue 3.5、Element Plus、uni-app | **国内多商户 Java 开源代表**；四端合一（PC 买家/商家/平台/IM 客服）、PC+移动可视化拖拽楼层与图片热区装修、商品定时上下架、卡密商品、预约服务商品、快递鸟电子面单、二级分销、直播带货、商家结算台账 | 模块体量庞大、业务耦合较重，新手直接二次开发学习成本较高 |
| **[ruoyi-vue-pro / yudao-cloud](https://github.com/YunaiV/yudao-cloud)**（`yudao-module-mall`） | 全开源（MIT） | B2C / SaaS 多租户 | Spring Boot 3 / Spring Cloud Alibaba、MyBatis-Plus、Redis、MQ、Vue 3 / uni-app | **代码规范与模块化典范**；开箱集成 RBAC、SaaS 多租户、统一支付中心；商城模块覆盖拼团、秒杀、砍价、满减送、组合购、积分商城、分销返佣、页面装修与完整售后退款 | 整体依托芋道大底座，若只想做极简独立商城需要按需裁剪无关系统模块 |
| **[Tigshop](https://github.com/tigshop/tigshop)** | 开源核心（Apache-2.0）+ 商业多版本 | B2C / B2B2C / O2O 多门店 / 跨境 | Spring Boot 3、Vue 3、TypeScript、uni-app（多端含小程序/App/鸿蒙） | **近年活跃度很高的新锐全场景商城**；前端体验较现代，覆盖自营、多商户、O2O 门店自提核销、多语言多币种跨境等业务形态 | 开源版聚焦标准 B2C，多商户/跨境/O2O 等进阶形态多位于商业版 |
| **[Mall4j](https://github.com/gz-yami/mall4j)** | 半开源（开源版 + 企业商业源码） | B2C / B2B2C / 供应链 / 跨境 | 新版 Spring Boot、Sa-Token、MyBatis-Plus、Redis、Vue 3 | **企业私有化交付成熟度高**；开源版结构干净、适合做 B2C 起步骨架，商业版生态覆盖多商户、ERP 对接、跨境全套方案 | 开源版功能精简，核心营销、分销、多商户需商业授权 |
| **[LikeShop](https://github.com/likeadmin-likeshop/likeshop)** / **CRMEB（Java 版）** | 开源核心 + 商业版 | B2C / 私域社交零售 | Spring Boot、MyBatis-Plus、Redis、Vue 3 / uni-app | **极度贴合国内私域与微信生态**；微信一键登录/地址导入、公众号模板消息、小程序直播、分销海报裂变、核销码、新人礼券、签到与积分玩法非常接地气 | 偏重私域营销与快速外包交付，高并发分布式架构深度略弱于大型平台方案 |
| **[litemall](https://github.com/linlinjava/litemall)** / **[newbee-mall](https://github.com/newbee-ltd/newbee-mall-plus)** | 全开源（MIT / GPL-3.0） | 轻量 B2C | Spring Boot、MyBatis、Vue / 微信小程序 | 结构极简、上手门槛最低，适合快速对照理解“商品 → 购物车 → 下单 → 后台发货”的最小闭环 | 偏教学演示定位，缺少 ES 搜索、分布式锁/高并发秒杀、复杂算价与财务对账 |
| **[Shopizer](https://github.com/shopizer-ecommerce/shopizer)** | 全开源（LGPL-2.1） | Headless B2C / 多店 | Java、Spring Boot、JPA、REST API | **海外 Java 无头电商（Headless）标杆**；API-First 设计清晰、天然支持多语言/多币种/多税区，适合学习国际化商品与税务建模 | 界面与国内电商交互习惯差异大，缺少微信/支付宝与国内常见促销玩法 |
| **[Broadleaf Commerce](https://github.com/BroadleafCommerce/BroadleafCommerce)** / **Apache OFBiz** | 开源核心 + 企业版 / Apache-2.0 | 企业级 B2C/B2B / ERP 一体化 | Java、Spring / 自研企业框架 | Broadleaf 的**可插拔交易工作流（Workflow）与多租户扩展机制**极具架构参考价值；OFBiz 覆盖进销存/财务总账/WMS/ERP 全链路 | 体量过重、架构偏传统企业级，不适合直接拿来做轻量互联网商城 |

#### 1.4.2 国际跨语言顶级开源商城（重点模仿其产品设计与现代架构）

虽然技术栈不是 Java，但下面 6 个国际顶级开源项目代表了全球电商系统在 **Headless 架构、规则引擎、多渠道模型和后台体验** 上的最高水准，非常值得在写 Java 设计时“跨界抄作业”：

| 项目名称 | 语言与技术栈 | 协议 | 最值得我们 Java 商城借鉴的核心设计 |
| :--- | :--- | :--- | :--- |
| **[MedusaJS](https://github.com/medusajs/medusa)**（及多商户衍生 **Mercur**） | TypeScript / Node.js / PostgreSQL | MIT（核心） | **“开源版 Shopify”与现代模块化典范**：① 极度解耦的 Commerce Modules（商品/库存/定价/履约独立）；② **支持自动补偿回滚的 Workflow 交易编排引擎**（下单任何一步失败自动执行反向补偿）；③ 极其清爽现代的 Admin 后台交互 |
| **[Saleor](https://github.com/saleor/saleor)** | Python / Django / GraphQL | BSD-3 | **多渠道（Multi-Channel）模型教科书**：同一个 SPU/SKU 可在“官网 PC / 微信小程序 / 海外站”等不同渠道独立配置定价、币种、上下架与仓库履约策略；强类型 GraphQL Schema 边界清晰 |
| **[Vendure](https://github.com/vendure-ecommerce/vendure)** | TypeScript / NestJS / GraphQL | MIT | **业内口碑最好的插件化扩展架构**：支付、物流、税率、促销条件与动作全部抽象为可组合策略接口，自定义字段（Custom Fields）无需改核心源码即可扩展实体 |
| **[Shopware 6](https://github.com/shopware/shopware)** | PHP (Symfony) / Vue 3 | MIT | **两大王牌运营功能**：① **Rule Builder（可视化条件规则引擎）**——运营用积木组合“新用户 AND 周末 AND 买满 ¥200 → 免运费/打9折”，通用于促销、运费与支付方式显隐；② **Shopping Experiences**（内容文章与商品卡片无缝混排的拖拽装修） |
| **[Magento Open Source](https://github.com/magento/magento2)** | PHP | OSL-3.0 | **企业级商品建模鼻祖**：经典的 **EAV（实体-属性-值）动态属性模型**、复杂商品类型抽象（简单品 / 可配置规格品 / 组合捆绑品 / 虚拟品 / 可下载品）以及强大的企业级 B2B 阶梯报价能力 |
| **[Bagisto](https://github.com/bagisto/bagisto)** / **[Sylius](https://github.com/Sylius/Sylius)** / **WooCommerce** | PHP (Laravel / Symfony / WordPress) | MIT / GPL | Bagisto 提供极易上手的后台多渠道与内置 AI 辅助商品描述生成；Sylius 以极度规范的 **DDD 状态机与领域解耦**闻名；WooCommerce 则展示了靠插件市场无限扩展生态的思路 |

#### 1.4.3 开源生态中最值得直接“抄作业”的 6 个招牌设计

把上述国内外开源项目里最精华、性价比最高的 6 个设计直接吸收到我们的 Java 商城设计中：

1. **数据库分域命名规范（源自 `macrozheng/mall`）**：表名前缀统一按领域隔离（`pms_` 商品、`inv_` 库存、`mkt_` 营销、`oms_` 交易、`pay_` 支付、`ums_` 会员、`cms_` 装修、`sys_` 系统），模块化清晰一目了然。
2. **交易编排 + 失败自动补偿机制（源自 `MedusaJS`）**：将“核价 → 锁券 → 锁库存 → 落订单 → 发延时消息”抽象为标准编排步骤（Step + Compensate），哪怕在模块化单体内也能保证异常回滚逻辑极度干净，未来拆微服务时天然契合 Saga 模式。
3. **可视化条件规则器（源自 `Shopware 6` / `Vendure`）**：将促销规则拆为 **Condition（条件：人群/满额/指定类目/时段） + Action（动作：立减/折扣/包邮/赠品）** 两个可插拔接口，用策略模式组合，彻底告别写死 `if/else`。
4. **多商品形态统一抽象（源自 `Magento` / `Lilishop`）**：在 `pms_spu.product_type` 上预留 `PHYSICAL`（实物快递）、`VIRTUAL_CODE`（卡密/兑换码自动发货）、`SERVICE_BOOKING`（预约/核销服务）、`BUNDLE`（组合套餐）扩展能力。
5. **拖拽式楼层装修 + 图片热区（源自 `Lilishop` / `yudao-mall`）**：首页与专题页通过 JSON Schema 动态驱动，运营可自由编排轮播、热区图、倒计时秒杀楼层、商品分组瀑布流。
6. **四端权限彻底隔离与 Headless API（源自 `Lilishop` / `Shopizer`）**：用 Sa-Token 的多账号体系将 C 端会员、B 端商家、平台管理员彻底隔离，所有能力以 REST API 对外暴露，一套 Java 后端同时驱动 Web、H5、小程序和管理后台。

> [!TIP]
> **调研总结论与自研定位建议**：
> 自研 Java 电商系统最稳健的“集大成”路线是：**以 `yudao / macrozheng` 的现代 Java 分域工程骨架为底，吸收 `Medusa / Shopware` 的编排与规则引擎抽象，参考 `小米有品 / 京东 / Lilishop` 的高转化前台与可视化装修体验**——一期以 B2C 自营闭环跑通全部生产级交易内核，底层预留 `shop_id`、`warehouse_id`、`channel_id` 与 `product_type`，为后续升级多商户、多渠道和复杂营销留足演进空间。

---

## 2. 业务蓝图：系统角色与核心领域划分

### 2.1 系统端形态与用户角色

1. **买家端（C 端）**：PC Web 商城（兼顾 SEO）、移动 H5 / 微信小程序。核心路径：浏览/搜索 → 商品详情与规格选择 → 领券/加购 → 确认订单与支付 → 物流追踪 → 评价/售后。
2. **平台运营后台（Admin 端）**：类目/品牌/属性管理、商品审核与上下架、首页装修（CMS）、促销活动与优惠券配置、订单履约与售后仲裁、财务对账、会员管理、RBAC 权限与审计日志。
3. **商家工作台（Seller 端，Phase 3 启用）**：店铺管理、自营/商家商品发布、店铺专属优惠券、订单发货、售后处理、账单提现。

### 2.2 业务全景领域架构图

```mermaid
flowchart TD
    subgraph Client["多端触达层"]
        C1["PC Web 商城"]
        C2["H5 / 微信小程序"]
        C3["平台运营后台 Admin"]
        C4["商家工作台 Seller (预留)"]
    end

    subgraph Traffic["流量与导购域"]
        T1["首页装修 CMS / 轮播专题"]
        T2["搜索中心 (Elasticsearch)"]
        T3["推荐与榜单"]
    end

    subgraph Core["核心交易与商品域"]
        P["商品中心 (类目/品牌/SPU/SKU)"]
        I["库存中心 (可售/锁定/扣减)"]
        M["营销与算价中心 (优惠券/满减/秒杀)"]
        Cart["购物车服务"]
        O["订单中心 (交易单/订单/状态机)"]
        Pay["支付与对账中心 (支付宝/微信/流水)"]
        AS["售后中心 (退款/退货/换货)"]
    end

    subgraph Support["基础支撑与履约域"]
        U["会员与账户中心 (认证/地址/积分)"]
        F["履约与物流中心 (运费模板/快递追踪)"]
        Sys["系统治理 (RBAC/风控/审计/通知)"]
    end

    Client --> Traffic
    Client --> Core
    Traffic --> P
    Cart --> P
    Cart --> M
    O --> P
    O --> I
    O --> M
    O --> U
    O --> F
    O --> Pay
    AS --> O
    AS --> Pay
    AS --> I
    Core --> Sys
```

---

## 3. 核心业务设计深潜（真实商城的“灵魂”）

### 3.1 商品中心设计（SPU / SKU 与类目解耦）

- **后台类目（管理类目）与前台类目（展示类目）分离**：
  - 后台类目是严格的树状结构（通常 3 级，如 `手机数码 → 手机 → 智能手机`），挂载商品**属性模板**，一旦上线尽量稳定。
  - 前台类目面向运营与买家导购（如“年货节”、“开学季数码”），可灵活映射到一个或多个后台类目、品牌或标签，随时调整而不影响商品归属。
- **属性体系三分法**：
  1. **销售属性（规格项）**：决定 SKU 笛卡尔积的属性（如颜色、内存容量），用于商品详情页规格选择器。
  2. **基础/描述属性（参数表）**：挂在 SPU 下的规格参数（如屏幕尺寸、电池容量、产地），用于详情页参数表和 ES 筛选。
  3. **关键属性**：用于唯一标识标品 SPU 的核心属性（如品牌 + 型号）。
- **SPU 与 SKU 职责边界**：
  - **SPU（Standard Product Unit）**：商品公共信息（标题、副标题、主图集、富文本详情、所属类目/品牌、销量汇总、运费模板、上架状态）。
  - **SKU（Stock Keeping Unit）**：最小交易与库存单元（唯一 `sku_code`、规格 JSON 如 `{"颜色":"钛金属","容量":"256G"}`、销售价、划线价、成本价、重量/体积、独立规格图）。

---

### 3.2 营销与统一算价引擎（将复杂度封印在域内）

> [!IMPORTANT]
> **电商架构黄金法则**：永远不要让购物车或订单服务自己去写优惠券、满减、会员折扣的叠加逻辑！营销域对外只暴露两个标准能力：**① 可用优惠查询**，**② 统一试算与核价（Price Calculation）**。

1. **标准算价流水线（责任链模式）**：
   `商品原价汇总` → `单品级活动（限时折扣/秒杀价/会员价）` → `跨品满减/满折` → `店铺优惠券` → `平台通用优惠券` → `积分抵扣` → `运费计算（满额包邮/按重计费）` = **最终应付金额**。
2. **优惠分摊与尾差处理（极其关键！）**：
   - 假设用户同时买了商品 A（¥100）和商品 B（¥200），使用了满 300 减 50 的平台券，实付 ¥250。
   - 若用户后续**只退商品 A**，应该退多少钱？绝不是 ¥100，也不是让客服手工算！
   - 算价引擎在下单时必须按比例分摊优惠，将每个 `order_item` 的 `discount_amount` 与 `pay_amount` 精确落库：
     - 商品 A 分摊优惠 = `floor(5000 * 10000 / 30000) = 1666` 分（¥16.66），实付 ¥83.34；
     - 最后一个商品 B 兜底尾差 = `5000 - 1666 = 3334` 分（¥33.34），实付 ¥166.66；
     - 保证恒等式：$\sum \text{item.pay\_amount} + \text{freight} = \text{order.pay\_amount}$。

---

### 3.3 库存中心设计（防超卖与三态模型）

在生产级电商中，不能只用一个 `stock` 字段：

- **库存三态**：
  - `total_stock`（账面总库存）
  - `locked_stock`（已下单未支付的锁定库存）
  - **可售库存** = `total_stock - locked_stock`
- **两种主流扣减策略对比**：
  - **拍下减/锁库存（主流推荐，淘宝/京东常规商品）**：提交订单立即锁定库存，30 分钟未支付则由延迟消息自动关单并释放 `locked_stock`；支付成功后扣减 `total_stock` 与 `locked_stock`。优点是付款后几乎不缺货；需配合风控防“恶意拍下占库存”（如单用户未支付订单数限制）。
  - **付款减库存**：下单不锁库，支付成功才扣库。容易出现“钱付了但没货需要退款”的差体验，仅适用于特定超卖容忍度低且风控弱的场景。
- **防超卖技术实现**：
  - **常规商品**：数据库单条原子 SQL 乐观更新：
    `UPDATE inv_sku_stock SET locked_stock = locked_stock + #{qty}, version = version + 1 WHERE sku_id = #{skuId} AND (total_stock - locked_stock) >= #{qty}`
    同时写入 `inv_stock_lock_log`（关联 `order_no`），保证释放与实扣操作**天然幂等**（防重复释放导致库存凭空变多）。
  - **高并发秒杀商品**：活动开始前将独立秒杀库存预热至 Redis，使用 **Redis + Lua 脚本**原子检查并预扣库存 + 校验每人限购，通过 RocketMQ 异步创建订单并落库。

---

### 3.4 订单中心：三层模型、状态机与全链路时序

#### 1. 三层订单模型（为多商户/多仓拆单做好准备）
- **`oms_trade`（交易主单）**：对应用户一次结账行为和一次支付（合并支付），聚合多个子订单总额。
- **`oms_order`（履约订单）**：按**店铺（`shop_id`）/ 仓库 / 商品类型（实物 vs 虚拟）**拆分后的独立履约单，拥有独立物流单号与状态机。
- **`oms_order_item`（订单明细项）**：对应具体某个 SKU 的购买记录，保存**下单时刻的完整商品快照**（标题、主图、SKU 规格 JSON、单价、分摊优惠、实付小计），是售后退款的最小粒度。

#### 2. 订单主状态机

```mermaid
stateDiagram-v2
    [*] --> PENDING_PAY : 提交订单并锁定库存
    PENDING_PAY --> CLOSED : 超时未支付或用户取消，释放库存
    PENDING_PAY --> PAID : 支付回调成功，实扣库存
    PAID --> CLOSED : 发货前全额退款，退回库存
    PAID --> SHIPPED : 商家发货并录入物流单号
    SHIPPED --> RECEIVED : 用户确认收货或超时自动收货
    RECEIVED --> COMPLETED : 过售后期交易完成并触发结算
    PAID --> AFTER_SALE : 申请仅退款
    SHIPPED --> AFTER_SALE : 申请退货退款
    RECEIVED --> AFTER_SALE : 申请售后
    AFTER_SALE --> CLOSED : 全部商品退款成功
    AFTER_SALE --> COMPLETED : 部分退款或售后驳回且完成
```

#### 3. 下单 → 支付 → 超时关单核心时序

```mermaid
sequenceDiagram
    actor Buyer as 买家
    participant Order as 订单服务
    participant Promo as 营销算价服务
    participant Stock as 库存服务
    participant MQ as RocketMQ
    participant Pay as 支付中心
    participant Channel as 支付宝/微信

    Buyer->>Order: 1. 进入结算页 (生成防重 Token)
    Order->>Promo: 2. 试算优惠与运费 (返回SKU分摊明细)
    Order-->>Buyer: 3. 展示应付金额与防重 Token

    Buyer->>Order: 4. 提交订单 (携带防重 Token)
    Order->>Order: 5. 校验防重 Token (Redis Lua 原子删除)
    Order->>Promo: 6. 二次核价并锁定优惠券
    Order->>Stock: 7. 锁定 SKU 库存 (写锁定流水)
    Order->>Order: 8. 创建 Trade / Order / OrderItem (快照)
    Order->>MQ: 9. 发送 30min 延时关单消息
    Order-->>Buyer: 10. 返回订单号与待支付状态

    alt 正常支付分支
        Buyer->>Pay: 11. 发起支付 (选择渠道)
        Pay->>Channel: 12. 统一下单获取支付参数
        Channel-->>Buyer: 13. 唤起收银台完成付款
        Channel->>Pay: 14. 异步回调通知 (验签 + 幂等更新)
        Pay->>MQ: 15. 发布支付成功事件
        MQ->>Order: 16. 更新订单为 PAID，通知库存实扣
    else 超时未支付分支
        MQ->>Order: 17. 30min 到期触发关单检查
        Order->>Pay: 18. 主动查单二次确认未支付并关支付单
        Order->>Stock: 19. 释放锁定库存 + 退还优惠券
        Order->>Order: 20. CAS 更新订单状态 PENDING_PAY -> CLOSED
    end
```

---

### 3.5 支付与资金对账中心

- **渠道抽象（策略模式）**：定义统一接口 `PaymentChannelStrategy`（`prepay`、`queryOrder`、`closeOrder`、`refund`、`verifyNotify`），对接支付宝、微信支付、以及开发测试期的 `MockPayStrategy`。
- **防止“掉单”与“重复回调”的三重保险**：
  1. **防重**：支付单号 `pay_no` 唯一索引 + 状态机 CAS 更新（仅允许 `INIT → SUCCESS`）。
  2. **防掉单**：除了接收第三方异步 Webhook，增加**定时补偿任务**（如支付发起后 1m/5m/15m 主动调用渠道查单接口）。
  3. **防并发冲突（支付与超时关单赛跑）**：关单前必须先调用第三方关闭支付单；若极端情况下关单后仍收到支付成功回调，自动触发**重复支付原路退款**并告警人工介入。
- **T+1 财务对账**：每日定时拉取微信/支付宝对账单，与本地 `pay_record` 和 `pay_refund_record` 逐笔比对金额与状态，生成差异账单表（长款/短款/状态不一致）。

---

### 3.6 售后与逆向流程设计

- **三大售后类型**：
  1. **仅退款**（未发货直接退，或已发货经审核同意无需退货）。
  2. **退货退款**（买家申请 → 审核通过下发退货地址 → 买家寄回填写运单号 → 仓库签收质检 → 触发原路退款）。
  3. **换货**（寄回验收后生成 0 元补发单）。
- **逆向资金与资产规则**：
  - 退款上限严格受限于 `order_item.pay_amount - order_item.refunded_amount`，绝不允许超额退款。
  - **优惠券返还**：订单未发货且整单取消/全额退款时，返还仍在有效期内的整单优惠券；部分退款通常不退优惠券，直接按分摊后实付金额退款。
  - **运费归属**：未发货全额退时退运费；已发货因买家个人原因退货通常不退原运费（后台可配置策略）。

---

## 4. 技术架构与选型方案（现代 Java 2026 基线）

### 4.1 架构演进策略：Modular Monolith（模块化单体）优先

> [!CAUTION]
> **切忌“一上来就强拆 15 个微服务”**：在团队规模不大或项目从 0 到 1 阶段，过早引入微服务会带来分布式事务（Seata）、链路排查、环境部署与接口联调的巨大开销。

**推荐采用“模块化单体（Modular Monolith）+ 清晰领域边界”架构**：
- 在一个 Maven 多模块工程内，按业务域严格划分独立子模块（`mall-product`、`mall-order`、`mall-payment` 等）。
- **强制规范**：模块间**禁止跨模块直连对方数据库表**，只能通过各自暴露的 `api`（Java Service 接口或领域事件）通信。
- 当业务量级上升、确实需要独立扩容（如把高并发的商品详情、搜索、秒杀独立拆出）时，只需将模块间调用替换为 OpenFeign / Dubbo RPC，即可低成本平滑演进至 Spring Cloud 微服务。

### 4.2 推荐技术栈清单

| 架构层次 | 推荐技术选型 | 选型理由 |
| :--- | :--- | :--- |
| **Java 运行时** | **JDK 21 LTS** | 长期支持版本，原生支持虚拟线程（Virtual Threads）、Record、模式匹配，现代 Spring 生态标配 |
| **核心应用框架** | **Spring Boot 3.4 / 3.5** | 生态最成熟，原生支持 Jakarta EE、Observability、虚拟线程配置 |
| **认证与权限** | **Sa-Token**（或 Spring Security 6 + JWT） | Sa-Token 在国内多端登录（C端会员 + B端管理员多体系隔离）、踢人下线、RBAC 上极其轻便直观 |
| **ORM 与迁移** | **MyBatis-Plus 3.5 + Flyway** | MyBatis-Plus 兼顾单表高效 CRUD 与复杂 SQL 掌控力；Flyway 严格版本化管理数据库 DDL 变更 |
| **关系型数据库** | **MySQL 8.0（InnoDB）** | 电商事务基石；订单号预埋用户 ID 基因位，方便远期按 `user_id` / `order_no` 水平分表 |
| **缓存与分布式锁** | **Redis 7 + Redisson + Caffeine** | Caffeine 本地缓存 + Redis 构成多级缓存；Redisson 处理分布式锁；Lua 脚本支撑秒杀库存预扣 |
| **搜索引擎** | **Elasticsearch 8 + IK 分词器** | 支撑亿级商品全文检索、拼音补全、品牌/规格聚合筛选、综合权重排序 |
| **消息队列** | **Apache RocketMQ 5.x**（或 RabbitMQ） | 原生支持**任意精度延时消息**（订单超时关闭神器）与**事务消息**（最终一致性） |
| **对象存储** | **MinIO（私有化）/ 阿里云 OSS** | 存储商品主图、详情图、用户评价图，配合 CDN 加速静态资源 |
| **接口文档与校验** | **SpringDoc OpenAPI 3（Knife4j）+ Bean Validation** | 自动生成可在线调试的 OpenAPI 文档，强校验入参 |
| **定时任务** | **XXL-JOB**（或 Spring Scheduler 起步） | 负责 T+1 对账、自动确认收货、支付补偿查单、营销活动上下线 |
| **可观测性** | **Micrometer + Prometheus + Grafana + OpenTelemetry** | 统一指标、日志（TraceId 透传）与链路追踪 |
| **前端技术栈** | **买家端：Vue 3 / Next.js（SEO）+ UniApp**<br>**后台：Vue 3 + TypeScript + Vite + Element Plus** | 前后端完全分离（Headless API-First），一套后端 API 同时服务 Web、H5、小程序与后台 |

### 4.3 系统部署与流量架构图

```mermaid
flowchart TD
    User["买家 / 运营人员"] --> CDN["CDN 静态资源加速"]
    User --> Nginx["Nginx / API Gateway (HTTPS / 限流 / 路由)"]

    subgraph AppCluster["Java 应用集群 (Modular Monolith / 可拆分服务)"]
        Portal["mall-portal-api (C端接口)"]
        Admin["mall-admin-api (管理后台接口)"]
        Worker["mall-worker (MQ消费 / 定时任务)"]
    end

    Nginx --> Portal
    Nginx --> Admin

    subgraph CacheAndSearch["缓存与检索层"]
        LocalCache["Caffeine 本地缓存 (热点商品)"]
        Redis[("Redis 7 集群 (缓存/锁/秒杀)")]
        ES[("Elasticsearch 8 (商品搜索)")]
    end

    subgraph AsyncAndStorage["消息与持久化层"]
        MQ(("RocketMQ 5 (延时关单/异步解耦)"))
        MySQL[("MySQL 8 主从集群")]
        OSS[("MinIO / OSS 对象存储")]
    end

    Portal --> LocalCache
    Portal --> Redis
    Portal --> ES
    Portal --> MySQL
    Portal --> MQ
    Admin --> MySQL
    Admin --> OSS
    Admin --> MQ
    MQ --> Worker
    Worker --> MySQL
    Worker --> ES
    Worker --> Redis
```

### 4.4 Maven 多模块工程结构规划

```text
java-mall/
├── pom.xml                          # 父 POM，统一管理 JDK21 / Spring Boot 3 / 依赖版本
├── mall-common/                     # 通用基础：统一返回 Result、错误码、分布式ID、工具类、分页对象
├── mall-infrastructure/             # 基础设施：Redis、Redisson、MQ、OSS、ES、Sa-Token 配置封装
├── mall-module-member/              # 会员域：用户、登录鉴权、收货地址、积分/等级、收藏足迹
├── mall-module-product/             # 商品域：类目、品牌、属性模板、SPU/SKU、评价
├── mall-module-inventory/           # 库存域：SKU 库存、预占/锁定/释放、库存流水
├── mall-module-promotion/           # 营销域：优惠券、满减活动、秒杀、统一算价分摊引擎
├── mall-module-trade/               # 交易域：购物车、交易单、订单、订单项快照、状态机、售后
├── mall-module-payment/             # 支付域：支付单、退款单、渠道策略(支付宝/微信/分账/Mock)、对账
├── mall-module-fulfillment/         # 履约域：运费模板、电子面单、物流轨迹订阅、多仓/自提核销
├── mall-module-search/              # 搜索域：ES 商品索引同步、关键词+向量混合搜索、聚合筛选
├── mall-module-cms/                 # 内容域：首页积木装修、轮播广告、专题页
├── mall-module-openapi/             # 开放平台：AppKey 验签、外部 ERP/WMS 对接、Webhook 推送中心
├── mall-module-ai/                  # 智能域：Spring AI (OpenAI 兼容)、智能导购、RAG 客服、上架助手
├── mall-module-system/              # 系统域：管理员、RBAC 权限、消息触达、风控审核、审计日志
└── mall-server/                     # 启动聚合模块（含 Flyway SQL、application.yml、Bootstrap）
```

---

## 5. 核心数据模型设计（ER 图与建表规范）

### 5.1 核心领域实体关系图（ER Diagram）

```mermaid
erDiagram
    pms_category ||--o{ pms_spu : "分类包含"
    pms_brand ||--o{ pms_spu : "品牌归属"
    pms_spu ||--|{ pms_sku : "包含规格"
    pms_sku ||--|| inv_sku_stock : "一一对应库存"
    inv_sku_stock ||--o{ inv_stock_lock_log : "记录锁定流水"

    ums_member ||--o{ ums_member_address : "拥有收货地址"
    ums_member ||--o{ mkt_user_coupon : "领取优惠券"
    mkt_coupon_template ||--o{ mkt_user_coupon : "实例化"

    ums_member ||--o{ oms_trade : "发起交易"
    oms_trade ||--|{ oms_order : "拆分为履约单"
    oms_order ||--|{ oms_order_item : "包含订单项快照"
    oms_trade ||--o{ pay_record : "关联支付单"
    oms_order_item ||--o{ oms_after_sale : "发起售后"
    oms_after_sale ||--o{ pay_refund_record : "触发退款单"
```

### 5.2 核心表设计要点与强制规范

1. **金额字段规范**：所有金额（原价、实付、运费、优惠分摊、退款额）**一律使用 `BIGINT` 以“分”为单位存储**（严禁 `FLOAT`/`DOUBLE`，优先于 `DECIMAL` 避免精度与运算开销），前端展示时格式化为元。
2. **分布式主键与单号规范**：
   - 内部关联主键：雪花算法 `BIGINT`（防暴露业务量，便于未来分库分表）。
   - 业务展示单号（如 `order_no`、`pay_no`）：`业务前缀(2位) + yyyyMMddHHmmss(14位) + 机器/序列(6位) + 用户ID后4位基因(4位)`，兼具可读性与分表路由能力。
3. **必备公共审计字段**：每张核心表包含 `created_at`、`updated_at`、`deleted`（软删标记，订单/财务流水表禁止物理删除），库存与订单表增加 `version` 乐观锁字段。
4. **核心表结构速览**：

| 表名 | 所属域 | 核心字段摘要 | 关键索引 / 约束 |
| :--- | :--- | :--- | :--- |
| `pms_spu` | 商品 | `id`, `shop_id`, `category_id`, `brand_id`, `title`, `sub_title`, `main_images(JSON)`, `detail_html`, `min_price`, `sales_count`, `status` | `(category_id, status)`, `(shop_id, status)` |
| `pms_sku` | 商品 | `id`, `spu_id`, `sku_code`, `spec_json`, `price`, `market_price`, `cost_price`, `image_url`, `weight_gram`, `status` | `UK(sku_code)`, `IDX(spu_id)` |
| `inv_sku_stock` | 库存 | `id`, `sku_id`, `warehouse_id`, `total_stock`, `locked_stock`, `warn_stock`, `version` | `UK(sku_id, warehouse_id)` |
| `inv_stock_lock_log` | 库存 | `id`, `order_no`, `sku_id`, `warehouse_id`, `qty`, `status(LOCKED/DEDUCTED/RELEASED)` | `UK(order_no, sku_id)`（幂等防重关键） |
| `oms_trade` | 交易 | `id`, `trade_no`, `member_id`, `total_amount`, `discount_amount`, `freight_amount`, `pay_amount`, `pay_status`, `expire_time` | `UK(trade_no)`, `IDX(member_id, created_at)` |
| `oms_order` | 交易 | `id`, `order_no`, `trade_no`, `shop_id`, `member_id`, `order_status`, `pay_amount`, `receiver_snapshot(JSON)`, `express_company`, `express_no`, `pay_time`, `ship_time`, `receive_time` | `UK(order_no)`, `IDX(trade_no)`, `IDX(member_id, order_status)` |
| `oms_order_item` | 交易 | `id`, `order_id`, `order_no`, `spu_id`, `sku_id`, `sku_snapshot(JSON)`, `unit_price`, `qty`, `total_amount`, `discount_amount`, `pay_amount`, `refunded_amount`, `after_sale_status` | `IDX(order_id)`, `IDX(order_no)` |
| `mkt_coupon_template` / `mkt_user_coupon` | 营销 | 券类型（满减/折扣）、门槛、面额、适用范围（全场/类目/指定SPU）、发放总量与领取上限、用户券状态（未使用/已锁定/已核销/已过期）、绑定 `order_no` | `IDX(member_id, status)` |
| `pay_record` | 支付 | `id`, `pay_no`, `trade_no`, `channel(ALIPAY/WECHAT/MOCK)`, `channel_trade_no`, `amount`, `status`, `notify_raw(TEXT)`, `paid_at` | `UK(pay_no)`, `IDX(trade_no)` |
| `oms_after_sale` | 售后 | `id`, `after_sale_no`, `order_id`, `order_item_id`, `member_id`, `type(REFUND_ONLY/RETURN_REFUND/EXCHANGE)`, `apply_amount`, `status`, `reason`, `proof_images(JSON)`, `return_express_no` | `UK(after_sale_no)`, `IDX(order_item_id)` |

---

## 6. 核心 API 契约与非功能架构保障

### 6.1 RESTful API 路由规范

- **路径隔离**：
  - C 端买家接口：`/api/v1/{domain}/...`（面向公网，强防刷、严格校验当前登录 `memberId` 数据归属）。
  - 管理后台接口：`/admin-api/v1/{domain}/...`（独立网关/鉴权体系，强 RBAC 权限校验与操作日志审计）。
  - 第三方回调接口：`/callback/v1/pay/{channel}`（免登录态，但强制严格验签与 IP 白名单）。
- **核心交易链路接口清单**：
  - `GET  /api/v1/search/products`：关键词、类目、品牌、价格区间、规格聚合搜索与排序
  - `GET  /api/v1/products/{spuId}`：商品详情聚合（SPU + 全量 SKU + 实时可售库存 + 可领优惠券）
  - `POST /api/v1/cart/items` / `PATCH /api/v1/cart/items/{skuId}`：加购、改数量、勾选状态
  - `POST /api/v1/orders/preview`：结算页试算（传入选中 SKU、收货地址、优惠券，返回精确分摊明细与下单防重 `confirmToken`）
  - `POST /api/v1/orders`：正式提交订单（携带 `confirmToken`，原子锁库建单）
  - `POST /api/v1/payments/prepay`：发起支付，返回渠道唤起参数
  - `POST /api/v1/after-sales`：按订单项发起退款/退货申请

### 6.2 高并发与稳定性保障设计

1. **商品详情页多级缓存**：
   - `CDN（图片/静态化碎片） → Caffeine 本地缓存（热点 Top 1% 商品，TTL 30s） → Redis（全量商品详情，TTL 10min + 随机抖动防雪崩） → MySQL`。
   - 商品修改或上下架时，通过数据库更新 + **延迟双删 / RocketMQ 订阅广播**刷新 Redis 与本地缓存，并异步更新 ES 索引。
   - **库存与价格动态分离**：静态详情重度缓存，实时库存与个性化到手价走轻量级高并发接口或短缓存，避免频繁失效大对象。
2. **秒杀流量漏斗防护（从外到内逐层拦截）**：
   - **前端层**：倒计时静态化、按钮防连点、图形/行为验证码削峰。
   - **网关层**：Sentinel 按 IP / 用户 ID 令牌桶限流，恶意爬虫直接拦截。
   - **缓存层**：本地内存标记 `soldOutMap`（售罄后直接内存快速失败，不打 Redis） + Redis Lua 脚本原子校验限购与预扣库存。
   - **异步层**：仅放行抢到名额的请求写入 RocketMQ，后端消费者按数据库承载能力匀速消费建单。
3. **接口幂等性设计**：
   - 下单接口：`confirmToken`（Redis 一次性令牌）+ 分布式锁（按 `memberId` 防并发重复下单）。
   - 支付回调 / MQ 消费：基于数据库唯一键（`pay_no` / `order_no + sku_id`）+ 状态机 CAS 条件更新（`WHERE status = 'PENDING_PAY'`）。

### 6.3 安全与风控基线

- **价格零信任**：前端提交订单只传 `skuId`、`qty`、`couponId`，后端必须重新查库并走算价引擎，严禁信任前端传入的任何单价或总额。
- **防水平越权（IDOR）**：所有订单详情、取消订单、收货地址、售后接口必须强制拼接 `AND member_id = #{currentMemberId}`。
- **数据安全**：密码使用 BCrypt 加盐哈希；手机号/收货地址在管理后台默认脱敏展示；第三方支付私钥由环境变量或密钥管理服务注入，严禁硬编码入库。

---

## 7. 全渠道终端、生态集成与 AI（OpenAI）智能化设计

除核心交易内核外，一个真正能扛住商业运营的现代电商系统，还必须补齐 **支付清结算深化、物流履约、供应链/ERP、多端触达、开放接口平台、AI 大模型集成** 及周边治理能力。

### 7.1 支付与清结算体系深化

| 能力模块 | 核心功能细项 | 生产落地要点 |
| :--- | :--- | :--- |
| **国内全场景通道** | 微信支付（小程序 JSAPI / PC Native 扫码 / H5 / APP）、支付宝（电脑网站 / 手机网站 / APP）、银联云闪付、聚合支付（拉卡拉/富友） | 统一 `PaymentChannelStrategy` 策略封装，按终端类型自动路由下单参数 |
| **站内钱包与卡券资产** | 储值余额、礼品卡抵扣、积分混合抵现、组合支付（如余额 + 微信混合付） | 余额变动必须走**独立账户资金流水表** + 乐观锁，严禁直接覆盖余额字段 |
| **跨境/海外渠道（预留）** | Stripe、PayPal、Apple Pay / Google Pay、多币种结算与汇率快照 | 交易单增加 `currency` 与下单时刻汇率快照，避开跨境汇率波动对账偏差 |
| **多商户分账（合规红线）** | 微信**电商收付通**、支付宝**直付通**、银行存管分账、平台抽佣与结算周期（T+7/过售后期结算） | **绝对不能触碰“二清”红线**：多商户模式下货款不能先沉淀进平台私户再手动转账，必须接入持牌支付机构的分账接口，由通道直接清分 |
| **高级财务能力** | 合单支付（多店铺一次付款）、花呗/信用卡分期、原路多次部分退款、T+1 自动对账单、商户提现审核与资金台账 | 定时任务拉取渠道日账单，与本地 `pay_record`/`pay_refund_record` 自动勾稽并告警差异单 |

---

### 7.2 物流与履约体系深化

- **运费模板引擎**：支持按**件数 / 重量 / 体积**计费，配置分省市首重续重、偏远地区加价、**指定不配送区域**拦截，以及满额/满件包邮规则。
- **电子面单与打单发货**：对接快递鸟 / 快递100 / 菜鸟电子面单 API，运营或仓库批量打印面单并自动回填运单号；支持**一单拆多包裹发货**（大件/多仓）与**同地址多订单合包发货**。
- **物流轨迹订阅推送**：发货后向物流聚合平台注册 Webhook 订阅，对方在“揽收 / 中转 / 派送 / 签收 / 异常件”状态变化时主动回调，本地缓存轨迹（大幅降低接口费用，且签收事件可自动触发确认收货倒计时）。
- **多元履约形态**：
  - 标准快递发货（实物主流）；
  - **到店自提（O2O 核销码）**：下单免运费，生成 6 位数字码/二维码，门店端扫码核销即完成履约；
  - **同城即时配送**：对接达达 / 顺丰同城 / 闪送 API，实现小时达；
  - **虚拟/卡密商品**：支付成功监听 MQ 事件，直接从加密卡池分配卡密或自动开通会员权益，无需发货环节；
  - **逆向退货物流**：支持买家预约快递上门取件、填单追踪、对接运费险理赔。

---

### 7.3 供应链、进销存与外部 ERP 对接

电商做大后，前端商城只是“冰山一角”，背后承接效率的是供应链系统：

| 层次 | 核心模块 | 关键业务能力 | 实施建议 |
| :--- | :--- | :--- | :--- |
| **SRM（供应商管理）** | 供应商档案、供货价目、采购单（PO）、采购入库/退货、采购对账 | 管控商品进货成本（算毛利的基础）、补货周期与供应商账期 | 自营重采购业务必做，轻量商城可先用成本价字段替代 |
| **WMS（多仓与库内）** | 多仓库管理、按收货地址**智能分仓路由**、仓库调拨、库存盘点、安全库存预警、批次与保质期（FEFO 先进先出） | 解决“同商品北上广分仓发货、生鲜美妆临期预警、缺货自动提醒采销补货” | 食品/美妆/多仓零售刚需；中小团队优先对接成熟第三方云仓 |
| **ERP 开放集成** | 标准 ERP 订单拉取、发货单号回传、库存增量/全量同步、财务凭证同步 | 真实企业普遍已在使用 **聚水潭、旺店通、管易云、金蝶/用友**，自研商城必须能无缝接进去 | **Phase 2 预留标准 OpenAPI 与 Webhook**，避免商城成为信息孤岛 |
| **S2B2C / 一件代发** | 上游供货商商品池同步、用户下单后自动推单给上游供应商直发、回传运单号并自动分润 | 轻资产无库存卖货模式（选品平台/分销商城核心能力） | 按需扩展，在订单表预留 `supplier_id` 与上游外部单号 |

---

### 7.4 全渠道多端矩阵设计（PC Web / 手机 H5 / App / 微信小程序 / 客服）

坚持 **Headless（一套 Java 后端 API 驱动全部终端）**，但各终端在体验和生态规则上差异极大，需要针对性设计：

| 终端形态 | 推荐技术栈 | 核心定位与适用场景 | 端侧独有能力与生产必避坑点 |
| :--- | :--- | :--- | :--- |
| **PC Web 端** | **Next.js (React)** 或 **Nuxt 3 (Vue)**（SSR） | 大屏浏览、标品参数对比、企业采购、**搜索引擎自然流量（SEO）** | 商品详情页/类目页必须做 **SSR/SSG 服务端渲染** 与动态 Meta/TDK/Sitemap，否则百度/Google 搜不到；支持扫码登录与支付宝/微信扫码付 |
| **手机 H5 端** | Vue 3 + Vite + Vant（或 uni-app H5） | 短信营销、微信群/朋友圈分享落地页、跨平台免安装即开即用 | 适配微信内置浏览器（微信公众号静默授权 + JSAPI 支付）与外部浏览器（拉起微信 H5 支付/支付宝手机网站支付） |
| **微信小程序端** | **uni-app（Vue 3）** 或原生小程序 / Taro | **国内私域与社交电商绝对主阵地**，获客与复购成本最低 | ① 微信 `code2Session` 登录 + 手机号授权加密解密；② 一键导入微信收货地址；③ 微信支付 JSAPI；④ 订阅消息模板（发货/退款/拼团提醒）；⑤ **强制对接微信“小程序发货信息管理服务”接口**（实物流水不上报微信会冻结资金结算）；⑥ 分享卡片、生成海报与视频号挂载 |
| **移动 App 端** | **uni-app / Flutter**（低成本双端）或原生 iOS/Android/鸿蒙 | 高频忠诚用户留存、大促弹窗召回、品牌旗舰体验 | 集成厂商 Push 推送（华为/小米/OPPO/vivo/APNs）、DeepLink / Universal Link 唤起指定商品页、扫码购、生物识别/快捷支付 |
| **IM 在线客服端** | WebSocket（Netty / Spring WebSocket）或接入第三方 IM | 售前咨询尺码/库存、售后纠纷沟通 | 支持一键发送**商品卡片、订单卡片**、客服快捷短语、聊天记录持久化、排队分配与 **AI 机器人无缝转人工** |
| **后台管理 / 商家端** | Vue 3 + TypeScript + Vite + Element Plus / Arco Design | 运营日常操作、商品批量导入导出、财务对账、拖拽装修 | 支持 Excel 异步批量导入导出（EasyExcel）、大屏经营图表（ECharts）、按钮级 RBAC 权限与操作审计 |

---

### 7.5 接口体系与 OpenAPI 开放平台设计

电商系统的接口不能只是一堆零散 Controller，应清晰划分为 **4 层接口边界**：

1. **端侧 C 端 API + BFF 聚合层（`/api/v1/**`）**：
   - 针对手机端弱网环境，对“首页”、“商品详情页”、“结算页”提供 **BFF 聚合接口**（后端并行拉取商品 + 库存 + 优惠券 + 评价概要，一次 HTTP 返回，减少前端串行请求 RTT）。
2. **后台与商家管理 API（`/admin-api/v1/**`、`/seller-api/v1/**`）**：
   - 独立鉴权体系、严格数据权限隔离（商家只能操作自己的 `shop_id` 数据）、高危操作（改价、退款、导出明细）记录审计日志。
3. **第三方被动回调 API（`/callback/v1/**`）**：
   - 承接微信/支付宝支付与退款回调、物流轨迹推送、微信消息事件；必须具备**验签 + 幂等去重 + 快速响应（耗时逻辑丢 MQ 异步处理）**。
4. **OpenAPI 开放平台与 Webhook（`/open-api/v1/**`）**：
   - 供外部 ERP（聚水潭/旺店通）、WMS、企业大客户或第三方插件集成。
   - **开放平台安全规范**：分配 `AppKey` + `AppSecret`，请求头强制校验 `X-App-Key`、`X-Timestamp`（±5 分钟过期防重放）、`X-Nonce`（Redis 防重放）、`X-Signature`（参数排序 + `HMAC-SHA256` 验签），配合租户级 QPS 限流与 IP 白名单。
   - **Webhook 事件订阅中心**：支持外部系统订阅 `order.created`、`order.paid`、`order.shipped`、`refund.succeeded`、`stock.changed` 等事件，采用 **RocketMQ 异步投递 + 指数退避重试（1m/5m/15m/1h）+ 签名 Header + 失败告警与手工重推**。

---

### 7.6 AI 与大模型能力设计（OpenAI / Spring AI 智能电商）

2026 年的新一代电商系统，**AI 不应只是挂在角落里的聊天浮窗，而是深度嵌入“搜、逛、问、买、运营”全链路的生产力引擎**。在 Java 生态中，推荐使用 **Spring AI**（或 **LangChain4j**），通过标准 **OpenAI 兼容协议**，实现一份代码自由切换 **OpenAI、DeepSeek、通义千问、Claude 或私有化部署模型（vLLM / Ollama）**。

#### 1. Java 电商 AI 集成架构图

```mermaid
flowchart LR
    User["买家 / 运营人员"] --> Gateway["AI 网关 / 统一对话接口 (SSE 流式输出)"]
    Gateway --> Guard["安全护栏 (Prompt注入过滤 / 频控 / 脱敏)"]
    Guard --> Orchestrator["Spring AI 编排层 (Agent / RAG / Router)"]

    Orchestrator --> LLM["大模型层 (OpenAI 兼容协议: GPT / DeepSeek / Qwen)"]
    Orchestrator --> VectorDB[("向量检索 (ES 8 Dense Vector / pgvector)")]
    Orchestrator --> Tools["确定性业务 Tools (Function Calling)"]

    subgraph BusinessTools["受控业务工具集 (严格权限校验)"]
        T1["商品语义与条件检索"]
        T2["实时查库存与算价试算"]
        T3["查本人订单与物流进度"]
        T4["售后政策知识库 RAG"]
        T5["经营指标只读 SQL 查询"]
    end

    Tools --> BusinessTools
```

#### 2. 六大高价值 AI 落地场景

| 面向端 | AI 功能场景 | 具体体验与商业价值 | Java 技术实现路径 |
| :--- | :--- | :--- | :--- |
| **C 端买家** | **AI 对话式智能导购** | 买家直接问“预算 3000 以内送长辈、续航好字大的手机有哪些，帮我对比两款”，AI 实时查库并输出**可点击加购的结构化商品卡片与对比结论** | Spring AI `Function Calling` 注册商品搜索、规格对比、算价试算 Tool，输出采用 Structured Output（JSON + 文本流式 SSE） |
| **C 端买家** | **AI 智能客服（售前 + 售后）** | 7×24 秒回发货时间、退换政策、尺码建议，并能实时查当前登录用户的订单物流；遇到情绪激动或纠纷自动携带上下文转人工客服 | 商品详情/售后规则切片入向量库（RAG） + 绑定当前 `memberId` 的只读订单/物流 Tool + 意图分类路由 |
| **C 端买家** | **AI 评价洞察摘要** | 商品评论区顶部自动展示“买过的人怎么说：优点（续航强/做工好）、槽点（略重）、尺码建议（建议拍大一码）” | 新评论累计达阈值后触发异步 MQ 任务，调用低成本小模型增量提炼摘要并缓存至 Redis/MySQL |
| **搜索域** | **AI 混合语义搜索（Hybrid Search）** | 解决“搜‘冬天东北抗冻外套’却搜不到‘加厚防风鹅绒服’”的关键词分词盲区，显著提升搜索无结果率与转化率 | 商品上架/编辑时异步生成 Embedding 写入 **Elasticsearch 8 `dense_vector`**，查询时用 **BM25 + kNN 向量检索 RRF 融合排序** |
| **B 端运营** | **AI 商品上架 & 跨境多语言助手** | 上传商品实拍图或几个卖点词，自动生成高点击 SEO 标题、结构化规格属性、详情页卖点文案，并一键翻译英/日/西语 | 调用多模态 Vision 模型（OpenAI GPT-4o 等兼容接口）识别商品图，按后台类目属性模板输出结构化 JSON 回填表单 |
| **B 端运营** | **AI 经营分析助手（ChatBI）** | 老板/运营直接问“过去 7 天退货率最高的 5 个商品是什么？可能原因是什么？”，自动生成数据图表与评论归因摘要 | 严格限定只读脱敏视图（View）或预定义指标查询 Tool，避免直接放开高危裸 SQL 执行 |

> [!WARNING]
> **AI 接入电商的三条生产铁律（安全与成本红线）**：
> 1. **资金与写操作零信任**：严禁让大模型自主决定折扣价格、直接改单或直接打款退款；Tool Calling 默认**只读**，任何写操作（如发起售后、加入购物车）只能生成“预填动作卡片”，必须由用户手动点击确认并走后端确定性校验。
> 2. **越权隔离**：Tool 执行时必须从后端鉴权上下文强注入 `currentMemberId` / `currentShopId`，绝不相信模型从 Prompt 里拼出来的 `userId`。
> 3. **成本与延迟控制**：按任务复杂度做**模型分级路由**（意图识别/评价摘要用轻量低价模型，复杂导购用强推理模型），高频问答加 Redis 语义缓存，所有对话接口均走 SSE 流式响应。

---

### 7.7 还有哪些容易被忽略的生产级功能与合规模块（查漏补缺）

除了显性的交易链路，真正上线商业运行后，以下 **7 块隐藏模块** 往往是决定系统能否平稳运营的关键：

- **统一消息触达中心（Notification）**：统一封装短信（阿里云/腾讯云）、站内信、邮件、微信订阅消息、App Push，提供模板管理、异步队列削峰、失败重试与**防骚扰频控**（如同一营销消息 24 小时内最多发 1 条）。
- **风控与内容安全（Risk Control）**：
  - 交易风控：单用户/同设备/同 IP 下单与领券频控、未支付占库存上限、黑名单拦截、行为/滑块验证码。
  - 内容安全：商品标题、买家评价、昵称、晒单图片接入敏感词过滤（DFA 算法）与第三方图文内容审核。
- **财税与数电票体系**：对接航信/百望云等数电票平台支持个人/企业抬头自动开票与红冲（退款同步冲红发票）；明确**优惠成本归属**（平台补贴 vs 商家承担），支撑真实财务毛利核算。
- **法律合规与资质红线（国内商用必看）**：
  - 域名 **ICP 备案**与公安联网备案（微信支付/小程序强制前提）；
  - 多商户平台（有第三方商家入驻）依法须办理 **EDI 许可证（在线数据处理与交易处理业务）**；
  - 个人信息保护法（PIPL / GDPR）：必须提供**隐私协议弹窗、账号一键注销与数据匿名化脱敏、敏感信息加密落库**。
- **内容社区与直播带货（按需）**：图文/短视频买家秀挂载商品卡片（UGC 种草）、小程序直播/自建直播推流挂载购物车弹窗、达人 CPS 佣金归因。
- **B2B 企业采购扩展（按需）**：阶梯批发价（买满 100/500 件自动降价）、询报价（RFQ）、企业子账号审批流下单、月结账期与授信额度。
- **国际化能力（i18n / 跨境预留）**：所有时间戳后端统一存 **UTC**（前端按用户时区渲染）、多语言表分离、多币种与海外税制（VAT / Sales Tax）计算预留。
- **大促容灾降级与质量体系**：大促极端流量下支持一键开关**柔性降级**（临时关闭推荐/评价/足迹/AI 导购，100% 算力保核心下单支付）；工程上配备 **CI/CD（GitHub Actions）+ Testcontainers 真实容器并发防超卖测试 + 数据库定时冷热备份演练**。

---

## 8. 深度技术选型对比与工程权衡（为什么这么选？）

技术选型没有“唯一标准答案”，关键在于看清每个选项的**优势、代价与适用边界**。

### 8.1 为什么默认选 Maven，而不是 Gradle？（深度对比）

很多开发者会纠结构建工具选 Maven 还是 Gradle，其实两者都可以构建本项目，核心取舍如下：

| 对比维度 | Apache Maven（默认推荐） | Gradle（Kotlin DSL，进阶可选） |
| :--- | :--- | :--- |
| **配置文件与可读性** | 声明式 XML（`pom.xml`），结构死板但极其统一，任何人打开都能秒懂依赖树与 BOM | 命令式/声明式脚本（`build.gradle.kts`），灵活简洁，但脚本写法因人而异，复杂后难排查 |
| **Java 电商生态契合度** | **国内 85%+ Java 电商/Spring Cloud Alibaba 开源项目（mall / yudao / lilishop）均以 Maven 为主**，复制配置、排依赖冲突几乎零坑 | 在 Android、Kotlin 及欧美大型多模块工程中更流行；国内 Spring 生态教程与镜像踩坑资料略少 |
| **多模块构建速度** | 常规全量构建略慢（可通过 `-T 1C` 并行编译 + Maven 4 / mvnd 守护进程提速） | **核心优势**：自带构建缓存与增量编译，模块超过 20~30 个时编译速度显著领先 |
| **版本升级稳定性** | 插件与主版本极其向后兼容，5 年前的 `pom.xml` 基本还能直接编过 | Gradle 大版本升级偶有 DSL 破坏性变更，需维护 Wrapper 与插件版本矩阵 |

> [!TIP]
> **选型建议**：
> - 如果追求**稳健、零学习成本、与国内 Java 电商生态及 CI/Docker 缓存无缝对接**，首选 **Maven + Maven Wrapper（`./mvnw`）+ 阿里云镜像源**。
> - 如果你本身熟悉 Kotlin DSL、追求极快的本地增量编译，或者计划把模块拆到 25 个以上，选 **Gradle 8/9（Kotlin DSL）+ Version Catalog（`libs.versions.toml`）** 完全可行，核心架构代码不受任何影响。

---

### 8.2 逐项核心组件选型 PK（怎么搞 & 为什么）

| 技术领域 | 推荐方案 | 主要备选方案 | 为什么这么选 / 什么时候换备选？ |
| :--- | :--- | :--- | :--- |
| **Java 版本** | **JDK 21 LTS** | JDK 17 LTS | JDK 21 是最新长期支持版，原生支持**虚拟线程（Virtual Threads）**——Spring Boot 3 一行配置即可开启，面对外部支付/物流/AI HTTP I/O 调用吞吐量暴涨，且无需写复杂响应式 WebFlux 代码 |
| **关系型数据库** | **PostgreSQL 16/17**（强烈推荐给含 AI 与免费演示项目）或 **MySQL 8.0**（国内传统标配） | TiDB（MySQL 兼容分布式） | **关键权衡**：国内运维团队最熟 MySQL 8.0；但 **PostgreSQL 有两大杀手锏**：① 原生 `JSONB` 索引（非常适合查 SKU 动态规格与快照）+ **`pgvector` 向量扩展**（零新增中间件即可跑 AI 语义搜索和 RAG）；② 免费云端演示生态（Neon / Supabase / Aiven）对 PostgreSQL 最友好！用标准 SQL + MyBatis-Plus 时两者切换成本很低 |
| **ORM 持久层** | **MyBatis-Plus 3.5** | Spring Data JPA / jOOQ | 电商存在大量复杂聚合查询、动态筛选、乐观锁条件更新（`WHERE total_stock - locked_stock >= qty`），MyBatis-Plus 既保留手写 XML SQL 的绝对掌控力，又省去 80% 单表 CRUD 样板代码；若团队偏重纯 DDD 领域模型与多库无缝切换，可选 JPA |
| **认证与权限** | **Sa-Token** | Spring Security 6 + JWT | 电商天然需要**多用户体系隔离**（买家 `Member` / 商家 `Seller` / 管理员 `Admin` 同库同服互不串权）、踢人下线、临时封禁，Sa-Token 几行代码即可优雅实现；若需严格对接企业级 OAuth2 / OIDC / SAML，则选 Spring Security 6 |
| **缓存与锁** | **Caffeine + Redis 7（Redisson）** | Valkey（Redis 开源分支） | Caffeine 本地缓存抗热点商品详情瞬时流量，Redis 承担分布式会话、购物车、分布式锁与秒杀 Lua 预扣；部署时可直接用完全兼容协议的 **Valkey** 避开 Redis 许可顾虑 |
| **消息队列** | **生产：RocketMQ 5.x** / **演示降配：Redis 延时队列或 Spring Event** | RabbitMQ / Kafka | RocketMQ 原生支持**任意精度延时消息**（订单超时关单）和**事务消息**，是国内电商首选；但单机吃内存（≥2GB），若服务器内存紧张（如 2C2G 或免费容器），优先换 **RabbitMQ** 或降配为 Redisson `RDelayedQueue` + 定时补偿扫描 |
| **商品搜索** | **生产：Elasticsearch 8** / **轻量：Meilisearch 或 PG 全文+pgvector** | OpenSearch | ES 8 生态最强、IK 中文分词与多维聚合无敌，但单节点起步消耗 1~2GB 内存；**10 万级以下商品或演示环境强烈建议用 Meilisearch**（Rust 编写，几十 MB 内存、开箱中文搜索+拼写容错+分面筛选）或直接用 PG |
| **AI 大模型接入** | **Spring AI**（OpenAI 兼容协议） | LangChain4j / 原生 HTTP SDK | Spring AI 是 Spring 官方亲儿子，与 Spring Boot 3 自动装配、可观测性（Micrometer）无缝融合，配置一个 `base-url` 和 `api-key` 即可一键切换 OpenAI、DeepSeek、通义千问、Gemini 或本地 Ollama |
| **对象存储** | **国内生产：阿里云 OSS** / **私有化：MinIO** / **海外与免费演示：Cloudflare R2** | 腾讯云 COS / AWS S3 | 统一基于 **AWS S3 兼容协议**封装 `StorageService`，一套代码随时切厂商；**Cloudflare R2 每月 10GB 免费且出站流量永久 0 元**，演示站绝不怕图片被刷流量产生天价账单 |

---

### 8.3 必做工程设计：“满血生产版”与“极简演示版”双 Profile 切换

Java 电商项目最容易遇到的尴尬是：**本地和生产架构很豪华（MySQL + Redis + RocketMQ + ES + MinIO），结果想部署一个在线 Demo 给别人看时，发现至少要 8GB~16GB 内存的服务器，根本跑不起来！**

解决方法是在架构层面强制通过 **接口抽象 + Spring `@Profile` / `@ConditionalOnProperty`** 实现双形态一键切换：

| 抽象接口 | `prod`（满血生产模式） | `demo-lite`（512MB 免费云容器演示模式） |
| :--- | :--- | :--- |
| `OrderTimeoutDispatcher`（超时关单） | RocketMQ 5 延时消息 | Spring Scheduler 定时扫描 + 内存/Redis 延时队列 |
| `ProductSearchService`（商品搜索） | Elasticsearch 8（IK 分词 + 向量） | PostgreSQL 全文检索 + `pgvector`（或 Meilisearch） |
| `PaymentChannelStrategy`（支付渠道） | 微信支付 / 支付宝真实通道 | 内置 `MockPayStrategy`（收银台扫码/一键模拟成功回调与退款） |
| `CacheManager`（缓存） | Caffeine + Redis 集群 | Caffeine 本地缓存 + Upstash 免费 Redis（可零 Redis 降级纯 Caffeine） |
| `StorageService`（图片存储） | 阿里云 OSS / MinIO | Cloudflare R2（10GB 免费零流量费） |
| **JVM 内存启动参数** | `-Xms2g -Xmx2g -XX:+UseZGC` | `-Xms128m -Xmx280m -XX:+UseSerialGC -XX:MaxMetaspaceSize=128m`（配合多阶段 Alpine 镜像，总容器内存压在 **400MB 以内**，稳稳跑进免费 512MB 容器！） |

---

### 8.4 其他容易踩坑的工程细节

1. **Docker 多阶段构建与镜像瘦身**：构建阶段用 `maven:3.9-eclipse-temurin-21` 编译，运行阶段用 `eclipse-temurin:21-jre-alpine` 仅拷贝分层 JAR（启用 Spring Boot Layered JAR），镜像体积从 800MB 压到 ~180MB，云平台部署拉取速度提升 4 倍。
2. **数据库版本强管控（Flyway）**：严禁手工登录线上数据库改表！所有表结构和演示初始化种子数据（商品/类目/管理员账号）全部写入 `db/migration/V1__init.sql`，新环境启动即自动建表灌数据。
3. **真实容器测试（Testcontainers）**：单元测试之外，用 Testcontainers 自动拉起真实数据库与 Redis 容器跑并发下单测试，验证 100 个并发线程抢 1 件库存时绝对不超卖、不死锁。
4. **全链路 `TraceId` 透传**：从 Gateway/Filter 入口生成 `traceId` 写入日志 MDC 与响应头 `X-Trace-Id`，异步线程和 MQ 消费同步传递，线上排查问题一秒串起整条调用链。

---

## 9. 部署架构与免费在线演示平台指南（2026 实测避坑版）

### 9.1 先回答：Hugging Face Spaces 还能免费部署 Java 商城吗？

很多 2024~2025 年的教程会教你“把 Spring Boot 打包成 Dockerfile 免费白嫖 Hugging Face Spaces（2 vCPU / 16 GB RAM）”，但 **2026 年政策已经发生重大变化，务必避坑**：

- **2026 年现状**：Hugging Face 自 **2026 年 7 月起** 收紧了免费账户的 SDK 权限——**免费个人账号目前仅支持 Static（纯静态前端）Spaces 和最多 2 个 ZeroGPU Gradio Spaces；新建 Docker Space 已要求升级付费 PRO（约 \$9/月起）或 Team 计划**。
- **就算付费也有的演示局限**：Spaces 的免费/基础 CPU 硬件 **48 小时无访问自动休眠**，且本地磁盘 **非持久化（重启数据全丢）**，所以依然必须外接托管数据库，且国内直连速度不稳定。
- **结论**：Hugging Face Spaces 依然可以用来免费托管**纯静态前端展示页**或 **AI 导购 Gradio 独立小组件**，但**不再适合作为 0 元运行 Java Spring Boot Docker 后端的首选平台**。

---

### 9.2 2026 免费 / 零成本云端演示平台全景对比

把商城拆成 **前端 + Java 后端 + 数据库 + Redis + 图片存储 + AI API** 组合部署，以下为 **2026 年底实测可用** 的主流平台与避坑清单：

| 分层 | 推荐平台 | 2026 免费额度与特性 | 是否需信用卡 | 核心限制 / 避坑提醒 |
| :--- | :--- | :--- | :--- | :--- |
| **前端托管**<br>（PC / H5 / Admin） | **Cloudflare Pages**（首推） / **Vercel** | 永久免费 + 全球 CDN + GitHub Push 自动构建预览；Cloudflare Pages 无月带宽硬上限 | 否 | Vercel 免费版仅限非商用 Hobby，国内部分地区直连略慢；Cloudflare Pages 绑自有域名极稳 |
| **Java 后端容器**<br>（Docker） | **Render（Free）** | 750 小时/月、512MB RAM / 0.1 CPU，直接连 GitHub 跑 Dockerfile | **否** | **15 分钟无访问休眠**，首次唤醒冷启动约 30~60 秒；JVM 必须配 `-Xmx280m` 防 OOM（且不要用 Render 自带免费 PG，30 天后会被删！） |
| **Java 后端容器**<br>（Docker） | **Northflank（Sandbox）** | 免费 Sandbox 额度内支持 2 个常驻容器服务 + 1 个数据库，**不休眠** | **否** | 适合跑轻量演示版 Java 服务，注意控制内存与磁盘不超免费额度上限 |
| **Java 后端容器**<br>（全能自托管王者） | **Oracle Cloud Always Free** | **永久免费 ARM 云主机（2026 年配额调整为 2 OCPU / 12 GB RAM）**，自带公网 IP | 是（仅验证不扣费） | **12GB 内存足够一台机跑满血 `Docker Compose`（Java + MySQL/PG + Redis + Meilisearch）**！注意：注册风控较严，且长期 CPU/内存利用率过低可能被判定闲置回收 |
| **Java 后端容器**<br>（Serverless） | **Google Cloud Run** | 每月慷慨免费额度（按请求数 + vCPU/内存秒计费），无流量自动缩零 | 是 | 极适合演示 API，配好预算上限告警防意外超额；注意海外访问延迟 |
| **其他容器避坑** | ~~Fly.io~~ / Koyeb / Railway | Fly.io **已取消免费档**；Koyeb 2026 年起要求绑卡（1 个 512MB 实例，1h 休眠）；Railway 首月 \$5 试用后仅 \$1/月额度 | 是 / 否 | 网上很多老文章仍推荐 Fly.io 免费跑 Java，2026 年已失效，直接跳过 |
| **免费托管数据库**<br>（PostgreSQL） | **Neon** / **Supabase** / **Aiven PG** | **Neon**：1GB/项目 + 100 CU-h/月（支持 `pgvector`）；**Supabase**：500MB + 1GB 存储；**Aiven**：1GB 独立实例（同时白送免费 Valkey 和 OpenSearch！） | **否** | Neon 闲置 5 分钟缩零（首查自动唤醒，毫秒级）；Supabase 7 天无访问暂停需后台手动点恢复 |
| **免费托管数据库**<br>（MySQL 兼容） | **TiDB Cloud Starter** | 永久免费 **5 GiB 存储 + 5000 万 RU/月**（最多 5 个实例），原生兼容 MySQL 协议 | **否** | **重大避坑**：PlanetScale（2024）和 **Aiven 免费 MySQL（2026 年 11~12 月正式下线）**均已取消！免费 MySQL 兼容目前首选 TiDB Cloud |
| **免费 Redis** | **Upstash Redis** / **Aiven Valkey** | Upstash 永久免费 256MB / 50 万次命令/月；Aiven 提供免费托管 Valkey | **否** | 演示期开启 Spring 缓存即可轻松控制在每月 50 万次命令以内 |
| **免费对象存储** | **Cloudflare R2** | 每月 **10 GB 存储免费 + 永久零出站流量费**，完全兼容 S3 协议 | 是（绑卡但超额才扣） | 替代阿里云 OSS 放演示商品图，彻底杜绝被恶意刷下行流量欠费 |
| **免费/低成本 AI** | **Google Gemini Free / DeepSeek / 硅基流动 / OpenRouter** | 均提供免费额度或极低单价（百万 Token 仅需几元人民币），全支持 OpenAI 兼容协议 | 否 | Spring AI 只需改配置里的 `base-url` 即可零代码切换，演示站建议对 AI 对话接口加 **单 IP 每日次数限制** 防刷爆额度 |

---

### 9.3 三套推荐部署落地方案（按场景直接抄）

#### 方案 A：0 元零信用卡“全托管云端演示套餐”（最适合简历/作品集在线 Demo）
- **组合**：`Cloudflare Pages`（PC 商城 + 后台前端） + `Render / Northflank`（Java 后端，开启 `demo-lite` 模式） + `Neon PostgreSQL`（含 `pgvector` 语义搜索）或 `TiDB Cloud`（MySQL 兼容） + `Upstash Redis` + 免费商品图床/R2。
- **优点**：一分钱不花、不需要信用卡、GitHub Push 自动触发部署，发一个 HTTPS 链接面试官就能直接体验完整下单与 AI 导购。
- **小技巧**：如果后端用 Render Free（15 分钟休眠），前端加载页友好提示“演示服务器唤醒中（约 30 秒）”，并在演示站内置**“一键体验管理员 / 一键体验买家 / 一键模拟支付成功”**快捷按钮，体验拉满！

#### 方案 B：0 元“满血全栈自托管套餐”（适合跑完整中间件与压测）
- **组合**：`Oracle Cloud Always Free（2C 12G ARM）` 一台机直接跑完整 `Docker Compose`（Java 后端 + MySQL/PG + Redis + Meilisearch/ES + RocketMQ + MinIO + Nginx + Prometheus/Grafana），套一层 Cloudflare CDN + 免费 HTTPS 证书。
- **优点**：全套生产级中间件原汁原味不阉割、常驻不休眠、可做 JMeter 压测和监控大屏演示。

#### 方案 C：国内极速演示 & 真实商用上线套餐（最适合微信支付 / 小程序上线）
- **组合**：**阿里云 / 腾讯云 2C4G 轻量应用服务器**（新客活动约 ¥60~150/年）+ 已备案域名 + 免费 SSL 证书 + 阿里云 OSS（或自建 MinIO）。
- **为什么国内商用必选国内云？**：
  1. **微信小程序和微信支付回调**强制要求 **国内已备案 HTTPS 域名**，海外免费 PaaS 域名无法配置到微信业务域名白名单；
  2. 国内访问延迟 20ms vs 海外 200ms+，体验差距肉眼可见；
  3. 随着业务增长，可无缝把单机 Docker 里的 MySQL / Redis / RocketMQ 替换为云厂商托管 RDS / Redis / RocketMQ 与 Kubernetes（ACK/TKE）集群。

---

## 10. 分阶段研发落地路线图

为了确保项目可控、每阶段都有可运行可演示的真实交付物，建议按三个阶段推进（可在 Maven 工程中按阶段增量启用 `mall-module-fulfillment`、`mall-module-openapi`、`mall-module-ai` 模块）：

```mermaid
flowchart LR
    P1["Phase 1: MVP 核心交易闭环 (4-6周)"] --> P2["Phase 2: 商业级完整商城 (4-6周)"]
    P2 --> P3["Phase 3: 高并发、全渠道与 AI 平台化 (按需)"]
```

| 阶段 | 目标定位 | 核心交付功能 | 验收里程碑 |
| :--- | :--- | :--- | :--- |
| **Phase 1：MVP 交易闭环** | 跑通真实生产级内核，单商户 B2C 可完整下单，且能 0 元上线可交互 Demo | 1. Maven 多模块骨架 + `prod`/`demo-lite` 双 Profile + Docker Compose 一键环境<br>2. 后台：类目/品牌/SPU/SKU 管理、基础运费模板与订单发货<br>3. 买家端（PC/H5 起步）：注册登录（Sa-Token）、地址管理、商品详情、购物车/立即购买、下单锁库存、超时关单、模拟/沙箱支付回调闭环、再次购买 | Testcontainers 并发集成测试通过（不超卖/超时自动释库/回调幂等）；上线在线演示地址可直接全流程下单 |
| **Phase 2：商业级完整商城** | 达到真实中小电商上线运营标准，补齐小程序与基础 AI | 1. 接入 Elasticsearch 8 / Meilisearch 商品分词检索与多维筛选<br>2. 营销与统一算价分摊引擎（满减 + 最优券推荐 + 精确分摊）<br>3. 完整售后中心（仅退款/退货退款/原路退款/库存回滚）与电子面单/物流轨迹订阅<br>4. 正式对接微信/支付宝支付（含小程序发货上报）+ T+1 对账任务<br>5. 首页装修 CMS、带图/追评体系、**微信小程序端**、基础 AI 能力（Spring AI 商品文案生成 + 智能客服 RAG） | 全链路真实支付/退款走通；多商品混合满减后部分退货退款金额精准到分；搜索响应 P99 < 100ms；小程序审核上线达标 |
| **Phase 3：高并发、全渠道与 AI 平台化** | 支撑大促秒杀、多商户/ERP 生态与深度 AI 导购 | 1. 限时秒杀专场（Redis Lua 预扣 + MQ 削峰 + Sentinel 限流）、拼团与预售<br>2. 多商户 B2B2C（商家入驻、跨店拆单、电商收付通合规分账）或供应链/外部 ERP 对接（OpenAPI + Webhook）<br>3. **深度 AI 能力**：混合向量语义搜索、AI 对话式智能导购（Tool Calling）、AI 评价摘要、ChatBI<br>4. IM 在线客服、App 端扩展、多级缓存压测调优及按需拆分微服务 | 压测验证秒杀万级 QPS 不超卖不宕机；ERP 可通过 OpenAPI/Webhook 自动化同步订单库存；AI 导购可准确调用实时库存与算价接口 |

---

## 11. 下一步启动前的关键决策清单

在正式建库写代码前，只需确认以下 6 个核心决策，即可直接进入**详细建表 SQL（Flyway 脚本）**与**Java 项目脚手架搭建**：

1. **业务模式起步选择**：先做 **单商户自营 B2C（预留 `shop_id`）**，还是一期直接做 **多商户 B2B2C**？
2. **数据库选型**：选传统国内标配 **MySQL 8.0**（演示可用 TiDB Cloud），还是选一步到位支持 `JSONB + pgvector` 的 **PostgreSQL 16/17**（演示可用 Neon / Supabase）？
3. **构建工具选择**：按文档默认用 **Maven**，还是你个人更偏好 **Gradle（Kotlin DSL）**？
4. **一期终端与演示目标**：优先部署到 **海外免费云（方案 A，做作品集/技术演示）**，还是 **国内轻量服务器（方案 C，准备接微信支付/小程序商用）**？
5. **AI（OpenAI / Spring AI）纳入时机**：是在 Phase 1 就做一个轻量版 **AI 导购/上架助手** 放进演示站当亮点，还是 Phase 2 再加？



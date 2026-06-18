# Phase 0 基线盘点

日期：2026-06-18  
范围：`mobile-uniapp` 用户端、内置 `backend` 客户接口、V1 资产与合规边界

## 1. 已验证来源

- Phase0 范围来自 `docs/mini-program-replication-v1-implementation-plan.md`。
- PRD 合规边界来自 `docs/mini-program-replication-prd.md`，但该文件中存在部分历史仓库路径引用，当前目录下未找到 `frontend/src/app/router/index.ts`、`backend/src/main/resources/db/migration/V1__init_schema.sql`、`backend/src/main/java/com/amberstudio/store/StoreController.java` 等旧路径，需要以后续当前文件为准。
- 当前项目是 uni-app / Vue 3 多端用户端，`package.json:5` 描述为 H5、微信小程序、抖音小程序客户端，脚本见 `package.json:55`、`package.json:84`、`package.json:92`。
- 当前目录不是 Git 仓库，实施阶段需要继续避免覆盖无关本地改动。

## 2. 前端页面基线

| V1 入口 | 目标页面 | 当前验证 | Phase0 结论 |
| --- | --- | --- | --- |
| 首页 | `pages/home/index` | 页面已注册于 `src/pages.json:4`，已存在品牌头、轮播、快捷服务、门店入口、订单查询、样片分类、预约须知结构，见 `src/pages/home/index.vue:52`、`src/pages/home/index.vue:72`、`src/pages/home/index.vue:98`、`src/pages/home/index.vue:116`、`src/pages/home/index.vue:127`、`src/pages/home/index.vue:138`、`src/pages/home/index.vue:165` | 可作为公开浏览起点，但前端 `getHomeData` 期望 `HomeData`，见 `src/api/home.ts:25`；后端当前返回 `List<HomePageContent>`，见 `backend/src/main/java/com/amberstudio/brand/BrandPublicController.java:36`，Phase2 需要 adapter |
| 预约 | `pages/store/list/index`、`pages/store/products/index`、`pages/product/detail/index` | 目标文件存在；`src/pages.json:12` 已注册 `pages/store/list/index`；首页跳转使用 `pages/store/list/index`，见 `src/pages/home/index.vue:42`；未再发现 `pages/stores/index` 业务路由 | Phase1 路由统一已完成，后续继续补商品详情和下单链路 |
| 商品列表 | `pages/store/products/index` | 页面存在，商品卡有本地占位图策略，见 `src/pages/store/products/index.vue:131`；点击商品仍提示详情开发中，见 `src/pages/store/products/index.vue:33` | Phase2 需要打通商品详情跳转 |
| 商品详情 | `pages/product/detail/index` | 页面已注册于 `src/pages.json:44`，当前仍显示“商品详情页开发中”，见 `src/pages/product/detail/index.vue:9` | Phase2 待建 |
| 订单 | `pages/customer/orders/index` | 页面已注册于 `src/pages.json:28`，当前仍显示“订单管理功能开发中”，见 `src/pages/customer/orders/index.vue:9` | Phase4 待建，Phase1 先接入 tabBar |
| 底片 | `pages/pickup/albums/index`、`pages/pickup/detail/index`、`pages/pickup/preview/index` | 相册、详情、预览、结果页已注册，见 `src/pages.json:76`、`src/pages.json:84`、`src/pages.json:92`、`src/pages.json:100` | 可作为 V1 底片 tab 基础，但 Phase5 需要接入客户登录态和下载安全策略 |
| 我的 | `pages/my/index` | 页面已注册于 `src/pages.json:20`，当前仍显示“会员中心、订单管理等功能开发中”，见 `src/pages/my/index.vue:7` | Phase3 待做高保真会员中心，Phase1 先接入 tabBar |

## 3. 会员中心目标页基线

会员中心 V1 必须包含以下模块，后续 Phase3 以此验收：

- 顶部头像/用户信息区：未登录显示头像占位和登录按钮；已登录显示头像、昵称、手机号脱敏、会员身份。
- `我的订单` 卡：标题、查看全部订单入口、四个状态入口。
- 四个状态入口：`待支付`、`待选片`、`底片`、`已完成`。
- 六宫格服务入口：`预约时间`、`我的订单`、`拍摄须知`、`门店地址`、`联系客服`、`样片首页`。
- 底部导航：V1 五栏为 `首页 / 预约 / 订单 / 底片 / 我的`。
- 底部品牌说明：只能使用影约云或业务方自有文案。

## 4. 视觉与壳层基线

- 全局字体为系统中文无衬线栈，见 `src/App.vue:10`、`src/App.vue:12`。
- 现有设计 token 在 `uni.scss:1` 到 `uni.scss:7`，包括 ink、muted、paper、card、accent、accent-strong、line。
- 通用页面壳层使用浅青灰背景、左右 30rpx、底部安全区，见 `src/styles/app.scss:1`、`src/styles/app.scss:4`、`src/styles/app.scss:5`。
- 通用卡片为白色、1px 浅边框、22rpx 圆角、低透明阴影，见 `src/styles/app.scss:29` 到 `src/styles/app.scss:35`。
- 主按钮、次按钮、禁用态和 active 缩放已有基础规则，见 `src/styles/app.scss:342` 到 `src/styles/app.scss:408`。
- 骨架屏已有基础线条和块状规则，见 `src/styles/app.scss:2057` 到 `src/styles/app.scss:2073`。

## 5. 后端数据覆盖盘点

| V1 数据对象 | 当前覆盖 | Phase0 结论 |
| --- | --- | --- |
| 品牌配置 | `brand_configs` 覆盖品牌编码、名称、Logo、简介、分享信息、主题色和状态，见 `backend/src/main/resources/db/migration/V2__customer_brand_models.sql:6` 到 `backend/src/main/resources/db/migration/V2__customer_brand_models.sql:19` | 已有基础表 |
| 首页装修 | `home_page_contents` 覆盖模块类型、排序、标题、JSON 配置和显隐，见 `backend/src/main/resources/db/migration/V2__customer_brand_models.sql:24` 到 `backend/src/main/resources/db/migration/V2__customer_brand_models.sql:35` | 已有基础表，返回结构需与前端归一 |
| 门店 | `store` 覆盖地址、电话、客服微信、坐标、营业时间、状态、图片、排序、隐藏，见 `backend/src/main/resources/db/migration/V1__core_tables.sql:6` 到 `backend/src/main/resources/db/migration/V1__core_tables.sql:24` | 已有基础表；状态注释仅 `OPEN / CLOSED`，V1 还需要规范 `PAUSED / HIDDEN` |
| 商品 | `product` 覆盖标题、描述、图片、分类、门店、状态和排序，见 `backend/src/main/resources/db/migration/V1__core_tables.sql:29` 到 `backend/src/main/resources/db/migration/V1__core_tables.sql:42` | 已有基础表 |
| 商品分类 | `product_categories` 覆盖分类名、图标、排序和状态，见 `backend/src/main/resources/db/migration/V2__customer_brand_models.sql:59` 到 `backend/src/main/resources/db/migration/V2__customer_brand_models.sql:67` | 已有基础表 |
| SKU | `product_skus` 覆盖价格、原价、包含底片、精修、时长、加片单价、库存和状态，见 `backend/src/main/resources/db/migration/V2__customer_brand_models.sql:72` 到 `backend/src/main/resources/db/migration/V2__customer_brand_models.sql:87` | 已有基础表 |
| 客户账号 | `customer_accounts` 覆盖 openid、unionid、手机号、手机号 hash、昵称、头像和登录时间，见 `backend/src/main/resources/db/migration/V2__customer_brand_models.sql:40` 到 `backend/src/main/resources/db/migration/V2__customer_brand_models.sql:54` | 已有基础表；未发现 `GET /api/customer/profile` |
| 订单 | `order` 覆盖客户、门店、商品、SKU、状态、支付状态、金额、预约日期、时段、排期、相册和取消信息，见 `backend/src/main/resources/db/migration/V1__core_tables.sql:47` 到 `backend/src/main/resources/db/migration/V1__core_tables.sql:73` | 已有基础表；缺门店/商品/SKU/规则快照字段和订单可见关系 |
| 排期 | `schedule` 覆盖门店、订单、棚位/人员、日期时间和状态，见 `backend/src/main/resources/db/migration/V3__schedule_album_photo_log.sql:6` 到 `backend/src/main/resources/db/migration/V3__schedule_album_photo_log.sql:23` | 已有基础表 |
| 相册/照片 | `album` 和 `photo` 覆盖订单、客户、门店、数量、状态、文件 key、缩略图 key、选择/精修状态，见 `backend/src/main/resources/db/migration/V3__schedule_album_photo_log.sql:28` 到 `backend/src/main/resources/db/migration/V3__schedule_album_photo_log.sql:67` | 已有基础表 |
| 支付流水 | `payment_transactions` 覆盖订单、内部流水、微信流水、金额、渠道、状态、openid 和支付时间，见 `backend/src/main/resources/db/migration/V2__customer_brand_models.sql:92` 到 `backend/src/main/resources/db/migration/V2__customer_brand_models.sql:106` | 已有基础表；接口当前是 `/api/wechat/pay/prepay`，不是 V1 规划的 `/api/customer/orders/{id}/pay` |
| 退款流水 | `refund_transactions` 覆盖订单、原支付、退款号、微信退款号、金额、比例、审核人和状态，见 `backend/src/main/resources/db/migration/V2__customer_brand_models.sql:111` 到 `backend/src/main/resources/db/migration/V2__customer_brand_models.sql:127` | 已有基础表；缺品牌维度退款规则配置 |
| 下载日志 | `download_logs` 覆盖客户、照片、相册、订单、下载 URL、IP、UA 和时间，见 `backend/src/main/resources/db/migration/V2__customer_brand_models.sql:132` 到 `backend/src/main/resources/db/migration/V2__customer_brand_models.sql:145` | 已有基础表；建议补 requestId 和短期 URL 有效期 |
| 选片 | `selection_link`、`selection_record` 覆盖链接、套餐快照、有效期、访问次数、提交记录和加片金额，见 `backend/src/main/resources/db/migration/V4__selection_reschedule.sql:6` 到 `backend/src/main/resources/db/migration/V4__selection_reschedule.sql:44` | 已有基础表 |
| 改期 | `reschedule_request` 覆盖原时间、新时间、原因、状态和审核信息，见 `backend/src/main/resources/db/migration/V4__selection_reschedule.sql:49` 到 `backend/src/main/resources/db/migration/V4__selection_reschedule.sql:65` | 已有基础表；缺改期次数、最晚改期时间等规则配置 |
| 操作日志 | `operation_log` 覆盖操作者、动作、目标、详情、requestId 和 IP，见 `backend/src/main/resources/db/migration/V3__schedule_album_photo_log.sql:72` 到 `backend/src/main/resources/db/migration/V3__schedule_album_photo_log.sql:87` | 已有基础表 |

## 6. 客户接口覆盖盘点

- 公开接口：品牌、首页、门店、门店商品、商品详情、商品 SKU 已由 `BrandPublicController` 暴露，见 `backend/src/main/java/com/amberstudio/brand/BrandPublicController.java:29`、`backend/src/main/java/com/amberstudio/brand/BrandPublicController.java:36`、`backend/src/main/java/com/amberstudio/brand/BrandPublicController.java:43`、`backend/src/main/java/com/amberstudio/brand/BrandPublicController.java:56`、`backend/src/main/java/com/amberstudio/brand/BrandPublicController.java:70`、`backend/src/main/java/com/amberstudio/brand/BrandPublicController.java:81`。
- 客户登录和绑手机号已由 `CustomerAuthController` 暴露，见 `backend/src/main/java/com/amberstudio/auth/CustomerAuthController.java:23`、`backend/src/main/java/com/amberstudio/auth/CustomerAuthController.java:33`。
- 客户订单创建、列表、详情、取消已由 `CustomerOrderController` 暴露，见 `backend/src/main/java/com/amberstudio/order/CustomerOrderController.java:37`、`backend/src/main/java/com/amberstudio/order/CustomerOrderController.java:83`、`backend/src/main/java/com/amberstudio/order/CustomerOrderController.java:104`、`backend/src/main/java/com/amberstudio/order/CustomerOrderController.java:121`。
- 客户订单创建当前只保存订单并扣减库存，见 `backend/src/main/java/com/amberstudio/order/CustomerOrderController.java:51` 到 `backend/src/main/java/com/amberstudio/order/CustomerOrderController.java:75`；尚未创建排期、相册、操作日志或规则快照。
- 客户取消当前只允许 `PENDING_PAYMENT`，见 `backend/src/main/java/com/amberstudio/order/CustomerOrderController.java:134` 到 `backend/src/main/java/com/amberstudio/order/CustomerOrderController.java:136`；Phase6 需要扩展为退款规则闭环。
- 客户相册、照片、选择和下载地址已由 `CustomerAlbumController` 暴露，见 `backend/src/main/java/com/amberstudio/customer/CustomerAlbumController.java:23`、`backend/src/main/java/com/amberstudio/customer/CustomerAlbumController.java:46`、`backend/src/main/java/com/amberstudio/customer/CustomerAlbumController.java:62`、`backend/src/main/java/com/amberstudio/customer/CustomerAlbumController.java:74`。
- 下载地址当前使用 `fileStorageService.getPublicUrl` 返回，见 `backend/src/main/java/com/amberstudio/customer/CustomerAlbumController.java:91`；Phase5 必须改为短期签名或后端代理。
- 微信支付当前接口为 `/api/wechat/pay/prepay` 和 `/api/wechat/pay/notify`，见 `backend/src/main/java/com/amberstudio/wechat/WechatPayController.java:19`、`backend/src/main/java/com/amberstudio/wechat/WechatPayController.java:30`；支付服务当前返回 mock prepay 参数，见 `backend/src/main/java/com/amberstudio/wechat/WechatPayService.java:63` 到 `backend/src/main/java/com/amberstudio/wechat/WechatPayService.java:65`，回调处理仍是注释占位，见 `backend/src/main/java/com/amberstudio/wechat/WechatPayService.java:86` 到 `backend/src/main/java/com/amberstudio/wechat/WechatPayService.java:95`。
- 未在当前 `src` 或 `backend` 中搜索到 `profile`、`orders/summary`、`CustomerProfile`、`CustomerOrderSummary` 相关实现，Phase3/4 需要新增或规范。

## 7. Phase0 待建/待补清单

- 前端：五栏 tabBar 图标与路由注册已完成，当前 tabBar 为首页、预约、订单、底片、我的，见 `src/pages.json:122` 到 `src/pages.json:156`；图标资源位于 `public/icons`。
- 前端：会员中心、订单中心、商品详情仍是占位或开发中提示，见 `src/pages/my/index.vue:9`、`src/pages/customer/orders/index.vue:9`、`src/pages/product/detail/index.vue:9`。
- 后端：订单快照字段、订单可见关系、改期次数、退款规则配置、下载有效期、requestId 下载审计需要补充。
- 接口：`GET /api/customer/profile`、`GET /api/customer/orders/summary`、`POST /api/customer/orders/{id}/pay` 尚未按 V1 规划落地。
- 合规：本地素材清单见 `docs/mini-program-replication-assets-inventory.md`；后续不得引入外部目标页图片、Logo、客服电话和真实门店数据。

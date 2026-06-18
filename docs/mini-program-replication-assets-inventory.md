# Phase 0 本地素材清单

日期：2026-06-18  
原则：所有 V1 素材必须为自有品牌、业务方授权素材或明确标注的临时占位素材；不得使用外部参考小程序的 Logo、图片、样片、客服电话、客服二维码、门店数据或页面截图。

## 1. 当前仓库已有素材

| 素材 | 当前路径 | 当前状态 | V1 处理 |
| --- | --- | --- | --- |
| favicon | `public/favicon.svg` | 已存在，`README.md:32` 说明 H5 图标已补齐 | 可保留，Phase1 不作为 tabBar 图标 |
| 首页 tab 默认图标 | `public/icons/home.png` | 已存在，48x48 PNG | 已接入五栏 tabBar |
| 首页 tab 选中图标 | `public/icons/home-active.png` | 已存在，48x48 PNG | 已接入五栏 tabBar |
| 预约 tab 默认图标 | `public/icons/appointment.png` | 已存在，48x48 PNG | 已接入五栏 tabBar |
| 预约 tab 选中图标 | `public/icons/appointment-active.png` | 已存在，48x48 PNG | 已接入五栏 tabBar |
| 订单 tab 默认图标 | `public/icons/orders.png` | 已存在，48x48 PNG | 已接入五栏 tabBar |
| 订单 tab 选中图标 | `public/icons/orders-active.png` | 已存在，48x48 PNG | 已接入五栏 tabBar |
| 底片 tab 默认图标 | `public/icons/albums.png` | 已存在，48x48 PNG | 已接入五栏 tabBar |
| 底片 tab 选中图标 | `public/icons/albums-active.png` | 已存在，48x48 PNG | 已接入五栏 tabBar |
| 我的 tab 默认图标 | `public/icons/my.png` | 已存在，48x48 PNG | 已接入五栏 tabBar |
| 我的 tab 选中图标 | `public/icons/my-active.png` | 已存在，48x48 PNG | 已接入五栏 tabBar |

## 2. V1 必需素材缺口

| 素材类型 | 用途 | 当前状态 | 建议格式 | 合规要求 |
| --- | --- | --- | --- | --- |
| 品牌 Logo | 首页、分享、会员中心、启动识别 | 未在 `public` 中找到独立 Logo 文件；当前首页使用文字品牌标记，见 `src/pages/home/index.vue:56` 到 `src/pages/home/index.vue:60` | PNG/SVG，透明背景，至少 256x256 | 必须为影约云或业务方授权 Logo |
| 首页 banner | 首页轮播 | 数据结构已支持 banner，见 `src/types/home.ts:15` 到 `src/types/home.ts:22`；本地未提供图片 | WebP/PNG/JPG，建议 750x360 或 2x 等比 | 使用自有摄影作品或授权活动图 |
| 样片分类图 | 首页样片分类、样片入口 | 数据结构已支持 `imageUrl`，见 `src/types/home.ts:24` 到 `src/types/home.ts:32`；无图时使用文字占位，见 `src/pages/home/index.vue:149` 到 `src/pages/home/index.vue:158` | WebP/JPG，正方形或 4:3 | 不得使用目标小程序样片图 |
| 门店图 | 门店列表、门店详情 | 后端 `store.image_url` 字段已存在，见 `backend/src/main/resources/db/migration/V1__core_tables.sql:19`；前端无图时使用文字占位，见 `src/pages/store/list/index.vue:94` 到 `src/pages/store/list/index.vue:95` | WebP/JPG，4:3 | 使用真实自有门店图或授权示意图，不复制参考页门店 |
| 商品封面 | 商品列表、商品详情 | 后端 `product.image_url` 字段已存在，见 `backend/src/main/resources/db/migration/V1__core_tables.sql:33`；商品列表无图时使用占位，见 `src/pages/store/products/index.vue:131` 到 `src/pages/store/products/index.vue:132` | WebP/JPG，4:3 或 1:1 | 使用自有套餐图或授权摄影图 |
| 客服二维码 | 联系客服、门店客服 | 后端已有 `store.contact_wechat`，见 `backend/src/main/resources/db/migration/V1__core_tables.sql:14`，但未发现二维码图片字段 | PNG，建议 512x512 | 必须是业务方客服二维码，不使用目标页客服 |
| 空状态图 | 无门店、无商品、无订单、无相册、下载失败 | 当前主要依赖文字状态和占位块 | SVG/PNG，可先用自绘简洁图形 | 不使用手绘风格目标页截图；必须能表达状态 |
| 分享图 | 微信分享卡片 | 后端 `brand_configs.share_image_url` 已存在，见 `backend/src/main/resources/db/migration/V2__customer_brand_models.sql:13` | JPG/PNG，平台推荐尺寸 | 使用自有品牌图 |

## 3. 素材命名建议

- tabBar：当前采用 `public/icons/home.png`、`public/icons/home-active.png`、`public/icons/appointment.png`、`public/icons/appointment-active.png`、`public/icons/orders.png`、`public/icons/orders-active.png`、`public/icons/albums.png`、`public/icons/albums-active.png`、`public/icons/my.png`、`public/icons/my-active.png`。
- 品牌与首页：`public/brand/logo.png`、`public/brand/share-card.jpg`、`public/banners/home-*.jpg`。
- 样片分类：`public/samples/category-portrait.jpg`、`public/samples/category-family.jpg` 等自有分类图。
- 空状态：`public/empty/empty-orders.svg`、`public/empty/empty-albums.svg`、`public/empty/empty-products.svg`、`public/empty/error-network.svg`。

## 4. 入库检查

每次新增素材前必须确认：

- 来源为自有、业务方授权或可商用授权，并记录授权来源。
- 文件名不包含外部参考品牌名、真实第三方门店名或目标页路径痕迹。
- 图片内容不出现第三方 Logo、客服电话、二维码、门店地址或未授权人物肖像。
- tabBar 图标在微信小程序构建中使用静态路径，不依赖远程 URL。
- 底片、样片和门店图默认走后端配置或本地占位，不把长期公开对象 URL 写死进前端代码。

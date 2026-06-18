# 影楼预约小程序复刻功能文档

版本：v1.0  
日期：2026-06-18  
对象：面向影楼/照相馆连锁门店的微信小程序、移动 H5、后台运营系统

## 1. 背景与目标

本文档用于指导实现一个“同类业务能力”的影楼预约小程序，而不是复制第三方小程序的代码、图片、文案、商标或受保护素材。产品目标是为照相馆提供从品牌展示、门店选择、商品预约、订单履约、底片下载、在线选片到后台经营管理的完整闭环。

已验证外部参考页为 `https://weixin.yuyue123.cn/wx/?bid=sg9ix50p`。浏览器访问后页面标题为“一悦照相馆”，首屏存在首页、预约、订单、底片、我的等底部入口；首页包含写真照、生日照、情侣照、轻婚纱、好友照、父母照、全家福等样片分类。接口响应中可见品牌名、简介、开放门店、产品列表、首页菜单、底部导航、预约说明、改期与退款规则、会员中心、底片下载、微信小程序客服等配置。

本仓库当前已具备影楼后台的核心基础能力：Vue 3 管理端路由覆盖仪表盘、订单、日程、门店、产品配置、客片管理、在线选片和系统设置，见 `frontend/src/app/router/index.ts:18`、`frontend/src/app/router/index.ts:24`、`frontend/src/app/router/index.ts:30`、`frontend/src/app/router/index.ts:36`、`frontend/src/app/router/index.ts:42`、`frontend/src/app/router/index.ts:48`、`frontend/src/app/router/index.ts:54`、`frontend/src/app/router/index.ts:60`。后端已有门店、产品、订单、排期、相册、选片、文件、支付、操作日志等数据表，见 `backend/src/main/resources/db/migration/V1__init_schema.sql:28`、`backend/src/main/resources/db/migration/V1__init_schema.sql:42`、`backend/src/main/resources/db/migration/V1__init_schema.sql:57`、`backend/src/main/resources/db/migration/V1__init_schema.sql:92`、`backend/src/main/resources/db/migration/V1__init_schema.sql:106`、`backend/src/main/resources/db/migration/V1__init_schema.sql:149`、`backend/src/main/resources/db/migration/V1__init_schema.sql:178`、`backend/src/main/resources/db/migration/V1__init_schema.sql:189`。

## 2. 产品范围

### 2.1 用户端范围

- 品牌首页：品牌信息、轮播/活动图、业务入口、样片专栏、服务说明、门店入口、客服联系。
- 门店选择：城市/门店列表、地理位置、营业状态、营业时间、联系电话、距离排序、门店搜索。
- 商品预约：按门店展示商品分类与商品卡，商品详情、套餐规格、价格、拍摄须知、可预约日期和时段、备注、下单支付。
- 订单中心：待支付、待确认、已预约、拍摄中、待选片、已完成、已取消等订单状态查询。
- 底片中心：订单关联相册、底片/精修片查看与下载、下载权限控制、水印与有效期控制。
- 在线选片：通过订单或分享链接进入，查看照片、选择照片、统计已选/加选数量、提交选片。
- 我的/会员中心：用户资料、手机号绑定、会员权益、优惠券/余额预留、联系客服、发票入口预留。

### 2.2 后台范围

- 门店管理：门店资料、营业状态、坐标、电话、营业时间、门店排序。
- 商品管理：分类、商品、套餐规格、上下架、门店适用、价格、包含张数、加片单价。
- 订单管理：订单创建、搜索、状态流转、支付状态、改期、取消、退款记录。
- 日程管理：按门店/棚位/日期查看排期，冲突检查、改期换棚。
- 客片管理：相册创建、底片上传、排序、重命名、删除、状态更新。
- 在线选片管理：生成链接、有效期、访问次数、提交记录、加片统计。
- 财务报表：订单金额、支付状态、日/周/月趋势、选片加片收入、日报导出。
- 系统管理：账号角色、权限、操作日志、请求追踪、文件存储配置、消息模板配置。

## 3. 角色与权限

- 游客：可查看品牌首页、门店列表、商品列表和公开说明；进入商品详情或下单时需登录。
- 微信用户/客户：可下单、支付、查看自己的订单、底片和选片链接。
- 门店主管：维护门店订单、排期、客户相册、选片链接。
- 摄影师/修图师：查看日程、维护拍摄/修图状态、上传与整理客片。
- 财务：查看订单金额、支付状态、退款与报表。
- 管理员：拥有门店、商品、账号、系统配置和全量数据权限。

本仓库已实现后台 JWT 登录、刷新、退出接口，见 `backend/src/main/java/com/amberstudio/auth/AuthController.java:22`、`backend/src/main/java/com/amberstudio/auth/AuthController.java:27`、`backend/src/main/java/com/amberstudio/auth/AuthController.java:32`、`backend/src/main/java/com/amberstudio/auth/AuthController.java:37`。安全配置当前放行登录、健康检查、公开选片和 Swagger，其余接口要求认证，见 `backend/src/main/java/com/amberstudio/common/config/SecurityConfig.java:37`。

## 4. 用户端功能规格

### 4.1 品牌首页

首页应由后台配置驱动，支持轮播图、图片魔方、活动专区、快速入口、样片专栏和底部导航。参考页已验证菜单包含预约时间、我的订单、拍摄须知、门店地址、联系客服、样片首页；底部导航包含首页、预约、底片下载、会员中心。

核心能力：
- 支持品牌 Logo、名称、简介、分享标题、分享图、分享描述。
- 支持首页模块化装修：图片、轮播、魔方、空白、富文本、样片分类。
- 支持样片分类：写真照、生日照、情侣照、轻婚纱、好友照、父母照、全家福等。
- 支持跳转类型：内部页面、商品详情、门店列表、外部 WebView、小程序客服。
- 首页所有图片和文案必须使用自有授权素材。

### 4.2 门店选择

外部参考页已验证门店列表接口返回 4 个开放门店，字段包括门店名、省市区、地址、电话、经纬度、营业时间、营业状态和门店图片。用户端应支持：
- 门店搜索：按门店名、城市、商圈、地址关键词过滤。
- 定位排序：用户授权位置后按距离排序；未授权时按运营排序。
- 门店状态：营业中、暂未营业、暂停预约、隐藏。
- 门店卡片：名称、地址、营业时间、电话、距离、导航、拨号。
- 多门店下单时订单必须绑定门店快照，避免后续门店改名影响历史订单。

后台已有门店列表、新增、编辑、状态更新接口，见 `backend/src/main/java/com/amberstudio/store/StoreController.java:27`、`backend/src/main/java/com/amberstudio/store/StoreController.java:33`、`backend/src/main/java/com/amberstudio/store/StoreController.java:39`、`backend/src/main/java/com/amberstudio/store/StoreController.java:45`。

### 4.3 商品与套餐

外部参考页已验证商品按门店加载，分类包含精致证件类、功能证件类、风格证件类、红底照产品、备婚专区、职场名片、生日写真、单人写真、情侣写真、闺蜜写真、母女照、父母照片、孕妇照、全家福、家庭日记、红底全家福、兄弟/闺蜜红底照、妆造通道等。

商品功能要求：
- 商品分类支持门店维度排序、显隐、图标。
- 商品卡展示商品图、名称、卖点、现价、原价、价格区间、标签。
- 商品详情展示套餐规格、包含底片/精修数量、拍摄时长、适用人数、妆造服务、交付周期、退款/改期规则。
- 支持 0 元预约、定金预约、全款支付三种售卖模式。
- 支持同一商品不同门店价格和库存/容量配置。
- 支持商品上下架和规格选项复用。

后台已有产品列表、上架产品、规格选项、新增、编辑、上下架接口，见 `backend/src/main/java/com/amberstudio/product/ProductController.java:27`、`backend/src/main/java/com/amberstudio/product/ProductController.java:33`、`backend/src/main/java/com/amberstudio/product/ProductController.java:39`、`backend/src/main/java/com/amberstudio/product/ProductController.java:45`、`backend/src/main/java/com/amberstudio/product/ProductController.java:51`、`backend/src/main/java/com/amberstudio/product/ProductController.java:57`。

### 4.4 预约下单

参考页中商品详情被登录页拦截，说明未登录可浏览门店与商品列表，进入详情或预约链路需要登录态。企业实现建议采用微信授权、手机号绑定和短信校验兜底。

下单流程：
1. 用户选择门店。
2. 用户选择商品/套餐规格。
3. 用户选择日期、时段、棚位或服务人员；系统实时检查冲突。
4. 用户填写姓名、手机号、备注、特殊要求；可选填写邮箱、证件号等扩展字段。
5. 用户确认预约说明、退款/改期规则。
6. 用户支付定金或全款。
7. 系统生成订单、排期、相册，进入待确认或已确认状态。

本仓库当前创建后台订单时会同时创建排期和相册，并检查棚位时间冲突，见 `backend/src/main/java/com/amberstudio/order/OrderService.java:79`、`backend/src/main/java/com/amberstudio/order/OrderService.java:84`、`backend/src/main/java/com/amberstudio/order/OrderService.java:85`、`backend/src/main/java/com/amberstudio/order/OrderService.java:104`、`backend/src/main/java/com/amberstudio/order/OrderService.java:113`。后续小程序用户端需要新增公开下单接口，并接入微信支付。

### 4.5 改期、取消与退款

参考页品牌配置中存在用户改期和退款规则：支持客户改拍摄时间，支持取消订单，并配置“拍摄前/后若干小时”的退款比例。企业实现要求：
- 改期规则：限制可改期次数、最晚改期时间、是否允许优惠订单改期。
- 取消规则：按拍摄开始前后时间计算退款比例。
- 退款流程：客户申请、系统计算可退金额、后台审核、支付通道原路退回、退款单状态回传。
- 异常处理：已拍摄、已出片、已下载、优惠券抵扣、部分支付等场景需单独配置。

### 4.6 订单中心

客户订单中心应按状态分组展示：
- 待支付：已创建但未完成支付。
- 待确认：已支付，等待门店确认。
- 已预约：门店确认并锁定档期。
- 拍摄中：到店拍摄或服务中。
- 待选片：相册已上传，等待客户选片。
- 修图中：客户已选片，等待精修交付。
- 已完成：底片/精修交付完成。
- 已取消/退款中/已退款：售后状态。

后台已有订单分页查询、详情、创建、编辑、状态更新、支付状态更新接口，见 `backend/src/main/java/com/amberstudio/order/OrderController.java:30`、`backend/src/main/java/com/amberstudio/order/OrderController.java:67`、`backend/src/main/java/com/amberstudio/order/OrderController.java:73`、`backend/src/main/java/com/amberstudio/order/OrderController.java:79`、`backend/src/main/java/com/amberstudio/order/OrderController.java:85`、`backend/src/main/java/com/amberstudio/order/OrderController.java:91`。

### 4.7 底片下载

底片中心应与订单和相册绑定：
- 客户只能查看自己订单关联的相册。
- 支持原片、精修片、水印图、压缩包下载。
- 支持下载有效期、下载次数、水印、禁用右键/长按提示等策略。
- 支持按照片状态展示：未选、已选、精修中、已交付。
- 支持照片隐私保护：对象存储私有桶、短期签名 URL、访问日志。

本仓库已有相册与照片上传、排序、重命名、软删除和状态更新接口，见 `backend/src/main/java/com/amberstudio/album/AlbumController.java:28`、`backend/src/main/java/com/amberstudio/album/AlbumController.java:34`、`backend/src/main/java/com/amberstudio/album/AlbumController.java:40`、`backend/src/main/java/com/amberstudio/album/AlbumController.java:49`、`backend/src/main/java/com/amberstudio/album/AlbumController.java:56`、`backend/src/main/java/com/amberstudio/album/AlbumController.java:62`、`backend/src/main/java/com/amberstudio/album/AlbumController.java:68`。文件当前通过 MinIO 上传并返回公开地址，见 `backend/src/main/java/com/amberstudio/file/MinioFileStorageService.java:30`、`backend/src/main/java/com/amberstudio/file/MinioFileStorageService.java:39`；生产建议改为私有桶加签名 URL。

### 4.8 在线选片

在线选片是小程序复刻中的核心差异化功能。用户可通过订单入口或一次性链接进入相册，选择套餐内照片和加选照片。

功能要求：
- 选片链接包含 token、订单、相册、客户快照、商品快照、有效期、状态、访问次数。
- 打开链接时校验存在性、状态和过期时间。
- 照片列表支持缩略图、预览、选择、取消选择、已选数量、套餐包含数量、超出数量。
- 提交后生成选片记录，更新相册已选数量和链接状态。
- 超出套餐数量时生成加片金额，可选择在线支付或到店支付。
- 后台可查看访问次数、完成时间、平均选片时长、加片转化率和加片收入。

本仓库已有后台选片链接接口和公开选片接口，见 `backend/src/main/java/com/amberstudio/selection/SelectionController.java:24`、`backend/src/main/java/com/amberstudio/selection/SelectionController.java:30`、`backend/src/main/java/com/amberstudio/selection/SelectionController.java:36`、`backend/src/main/java/com/amberstudio/selection/SelectionController.java:42`、`backend/src/main/java/com/amberstudio/selection/SelectionController.java:48`、`backend/src/main/java/com/amberstudio/selection/SelectionController.java:54`、`backend/src/main/java/com/amberstudio/selection/SelectionController.java:59`。服务层已实现打开链接访问次数加一、提交选择、校验照片归属、更新选片状态和加片数量，见 `backend/src/main/java/com/amberstudio/selection/SelectionService.java:136`、`backend/src/main/java/com/amberstudio/selection/SelectionService.java:144`、`backend/src/main/java/com/amberstudio/selection/SelectionService.java:151`、`backend/src/main/java/com/amberstudio/selection/SelectionService.java:171`、`backend/src/main/java/com/amberstudio/selection/SelectionService.java:173`、`backend/src/main/java/com/amberstudio/selection/SelectionService.java:175`。

## 5. 后台功能规格

### 5.1 运营装修后台

需要新增小程序装修后台，支持：
- 品牌配置：名称、Logo、简介、分享设置、主题色、服务范围。
- 首页模块：轮播、魔方、图片、富文本、入口菜单、样片分类。
- 底部导航：标题、图标、选中图标、路径。
- 服务说明：拍摄须知、预约说明、退款说明、隐私说明。
- 扩展字段：如门店微信、特殊要求备注、邮箱、证件号。

### 5.2 门店与排期后台

门店后台需支持门店资料、营业状态、门店隐藏、营业时间、坐标、联系电话、门店客服二维码。排期后台需支持：
- 棚位/摄影师/化妆师资源配置。
- 按日历查看资源占用。
- 冲突检查。
- 改期换棚。
- 临时停约、节假日营业时间。

本仓库已有工作室/棚位查询、排期查询、冲突检查和改期换棚接口，见 `backend/src/main/java/com/amberstudio/schedule/ScheduleController.java:28`、`backend/src/main/java/com/amberstudio/schedule/ScheduleController.java:34`、`backend/src/main/java/com/amberstudio/schedule/ScheduleController.java:44`、`backend/src/main/java/com/amberstudio/schedule/ScheduleController.java:50`。

### 5.3 财务与报表后台

财务模块要求：
- 支付流水：订单号、支付单号、微信交易号、金额、渠道、状态、支付时间。
- 退款流水：退款单号、原支付单、退款金额、退款比例、审核人、退款状态。
- 经营看板：预约量、到店量、成交额、待服务订单、加片收入、退款金额。
- 导出：日报、订单明细、支付明细、选片加片明细。

本仓库已有订单状态统计、趋势统计、今日档期和日报导出接口，见 `backend/src/main/java/com/amberstudio/report/DashboardController.java:29`、`backend/src/main/java/com/amberstudio/report/DashboardController.java:38`、`backend/src/main/java/com/amberstudio/report/DashboardController.java:48`、`backend/src/main/java/com/amberstudio/report/DashboardController.java:57`。

### 5.4 审计与安全后台

要求：
- 关键操作写入操作日志：订单创建/修改、状态变更、支付退款、上传/删除照片、生成选片链接、客户提交选片。
- 每个请求带 `X-Request-Id`，便于日志追踪。
- 后台按角色授权，敏感操作二次确认。
- 客户照片、手机号、订单数据按最小权限访问。

本仓库已有操作日志表，见 `backend/src/main/resources/db/migration/V1__init_schema.sql:189`；操作日志服务会记录操作者、动作、目标、详情和 requestId，见 `backend/src/main/java/com/amberstudio/operation/OperationAuditService.java:21`。

## 6. 核心状态机

### 6.1 订单状态

- `待支付`：订单已创建，等待支付。
- `待确认`：支付成功，门店未确认。
- `已确认`：门店确认服务时间。
- `拍摄中`：客户到店或服务开始。
- `待选片`：相册已上传，等待客户选择。
- `修图中`：客户完成选片，等待精修。
- `已交付`：照片交付完成。
- `已取消`：订单取消。
- `退款中`：退款申请已提交。
- `已退款`：退款完成。

### 6.2 排期状态

- `pending`：订单创建后的默认占位。
- `confirmed`：门店确认。
- `completed`：拍摄完成。
- `cancelled`：取消，不再参与冲突。

本仓库冲突检查已排除 `cancelled` 排期，见 `backend/src/main/java/com/amberstudio/order/OrderService.java:276`。

### 6.3 选片链接状态

- `进行中`：客户可打开和提交。
- `已完成`：客户已提交选片。
- `已失效`：后台手动失效或过期。

本仓库公开选片接口已校验链接状态和过期时间，见 `backend/src/main/java/com/amberstudio/selection/SelectionService.java:237`、`backend/src/main/java/com/amberstudio/selection/SelectionService.java:243`、`backend/src/main/java/com/amberstudio/selection/SelectionService.java:246`。

## 7. 数据模型建议

在当前表结构基础上建议补充以下实体：
- `mini_program_pages`：装修页面基础信息。
- `mini_program_page_blocks`：页面模块 JSON 配置。
- `product_categories`：商品分类。
- `product_store_prices`：商品门店价、门店库存、门店适用。
- `product_skus`：套餐规格、包含张数、拍摄时长、加片单价。
- `customer_accounts`：微信 openid/unionid、手机号、昵称、头像。
- `customer_order_visible`：客户与订单绑定关系，防止手机号复用导致越权。
- `payment_transactions`：微信支付流水。
- `refund_transactions`：退款流水。
- `download_logs`：底片下载记录。
- `message_tasks`：订阅消息、短信、选片提醒任务。

## 8. API 规划

### 8.1 用户端公开接口

- `GET /api/public/brand/{brandCode}`：品牌配置。
- `GET /api/public/pages/home?brandCode=`：首页装修。
- `GET /api/public/stores?brandCode=&lng=&lat=&keyword=`：门店列表。
- `GET /api/public/stores/{id}/products`：门店商品分类与商品。
- `GET /api/public/products/{id}`：商品详情。
- `GET /api/public/stores/{id}/slots?date=&productId=`：可预约时段。

### 8.2 用户端登录接口

- `POST /api/customer/auth/wechat-login`：微信 code 登录。
- `POST /api/customer/auth/bind-phone`：手机号绑定。
- `POST /api/customer/orders`：创建预约订单。
- `POST /api/customer/orders/{id}/pay`：发起微信支付。
- `GET /api/customer/orders`：我的订单。
- `GET /api/customer/orders/{id}`：订单详情。
- `POST /api/customer/orders/{id}/reschedule`：客户改期申请。
- `POST /api/customer/orders/{id}/cancel`：客户取消/退款申请。
- `GET /api/customer/albums`：我的相册。
- `GET /api/customer/albums/{id}/photos`：我的照片。
- `GET /api/customer/photos/{id}/download-url`：获取短期下载地址。

### 8.3 后台接口复用

当前后台接口可继续作为管理端基础接口，包含门店、产品、订单、排期、相册、选片和报表。需要新增用户端 customer 命名空间，避免把后台接口直接暴露给小程序。

## 9. 非功能要求

- 性能：用户端首页首屏接口 P95 小于 800ms；门店商品列表 P95 小于 1s；图片使用 CDN 和缩略图。
- 可用性：订单、支付、选片提交链路需具备幂等设计；支付回调必须可重放。
- 安全：客户照片默认私有访问；手机号、openid、订单信息脱敏展示；所有客户接口校验订单归属。
- 合规：使用自有品牌、文案、图片和授权字体；不得抓取或盗用第三方小程序素材。
- 可观测：所有核心接口记录 requestId、耗时、错误码；支付和退款有独立审计。
- 备份：数据库每日备份；对象存储开启版本控制或生命周期策略。

## 10. 分期实施计划

### MVP 阶段

- 用户端：首页、门店选择、商品列表、商品详情、预约下单、我的订单。
- 后台：门店、商品、订单、排期、相册上传。
- 基础设施：微信登录、微信支付、MinIO/对象存储、短信或订阅消息。

### V1 阶段

- 底片下载、在线选片、选片链接、加片统计。
- 改期取消、退款规则、操作日志、日报导出。
- 装修后台第一版。

### V2 阶段

- 会员中心、优惠券、储值卡、发票、评价、营销活动。
- 多角色精细权限、消息自动化、私有桶签名下载。
- 数据看板和门店经营分析。

## 11. 验收标准

- 未登录用户可以打开首页、浏览门店和商品列表。
- 登录用户可以完成选择门店、选择商品、选择时段、支付、生成订单。
- 订单创建后后台可看到订单、排期和相册。
- 同一资源同一时间段重复预约必须被拦截。
- 后台可上传照片并生成客户可访问相册。
- 客户可在有效期内打开选片链接并提交选片。
- 选片提交后后台可看到已选数量、加片数量、完成时间。
- 客户只能访问自己的订单、相册和底片。
- 关键操作在操作日志中可追踪。

## 12. 风险与边界

- 外部小程序商品详情和下单页需要登录后才能查看，本文档中商品详情后的支付字段属于根据业务链路和已验证配置做出的产品推断。
- 当前仓库后台文档和部分 Java 字符串存在编码显示异常，引用以实际文件路径和行号为准。
- 当前文件服务返回公开 URL，生产级底片下载需要改为私有对象存储加签名 URL。
- 当前仓库已实现后台订单创建，但小程序客户下单、微信登录、微信支付、退款回调和装修后台仍需新增。
- 复刻实现必须替换第三方品牌素材、页面图片、客服电话、门店数据和文案，避免侵权与数据合规风险。

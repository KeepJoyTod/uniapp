# 影楼预约小程序全站 V1 复刻实施计划

版本：v1.0  
日期：2026-06-18  
适用范围：`mobile-uniapp` 用户端、内置 `backend` 客户端接口、基础运营配置

## 1. 目标与边界

本计划用于把 `mobile-uniapp` 从客户取片工具扩展为影楼预约小程序 V1：覆盖首页、预约、订单、底片、我的、在线选片、改期取消、基础支付和装修配置第一版。

复刻目标是参考小程序的业务结构、信息架构、交互路径、移动端视觉密度和状态反馈，不复制第三方代码、图片、文案、商标、客服电话、门店数据或其他受保护素材。素材和文案必须使用自有品牌或业务方授权资源，延续 `docs/mini-program-replication-prd.md:9` 的合规边界。

当前已验证缺口：

- `src/pages.json:114` 当前 tabBar 只有 `首页`、`我的` 两项，V1 需要扩展为五栏。
- `src/pages/my/index.vue:7` 仍是会员中心占位页。
- `src/pages/customer/orders/index.vue:7` 仍是订单中心占位页。
- `backend/src/main/java/com/amberstudio/order/CustomerOrderController.java:37` 已有客户下单接口，但当前只创建订单和扣库存，尚未形成排期、相册、支付、退款闭环。

## 2. V1 成功标准

- 未登录用户可以打开首页，浏览门店、商品列表、商品详情公开信息和服务说明。
- 登录用户可以完成选择门店、选择商品/套餐、选择日期时段、创建订单、发起支付。
- 底部导航包含 `首页 / 预约 / 订单 / 底片 / 我的`，五个入口在 H5 和微信小程序中均可访问。
- 会员中心高保真覆盖：用户头部、登录按钮、订单卡、四个订单状态入口、六宫格服务入口、底部品牌/技术说明。
- 订单中心按状态查询，支持待支付、待确认、已预约、拍摄中、待选片、修图中、已完成、已取消/退款。
- 底片中心只展示当前客户有权访问的相册和照片，下载使用短期签名 URL 或后端代理流，不暴露长期公开对象地址。
- 在线选片支持缩略图、预览、选择/取消、套餐内数量、加选数量、提交结果。
- 改期取消规则在前端展示和后端判断保持一致。
- 核心链路具备最小自动化验证：类型检查、单元契约、H5 冒烟、构建验证。

## 3. 信息架构与页面映射

| 业务入口 | 目标页面 | 当前状态 | V1 处理 |
| --- | --- | --- | --- |
| 首页 | `pages/home/index` | 已有基础实现 | 接入装修配置、服务菜单、样片分类、门店/订单入口 |
| 预约 | `pages/store/list/index`、`pages/store/products/index`、`pages/product/detail/index` | 部分页面已存在 | 形成门店到商品详情到下单的完整链路 |
| 订单 | `pages/customer/orders/index` | 占位 | 实现状态 tabs、订单卡、详情和操作入口 |
| 底片 | `pages/pickup/albums/index`、`pages/pickup/detail/index`、`pages/pickup/preview/index` | 取片链路已有基础 | 接入客户登录态和 tabBar，强化权限、空状态、下载策略 |
| 我的 | `pages/my/index` | 占位 | 高保真实现会员中心样板页 |
| 登录 | 新增或复用客户登录适配层 | 取片登录与客户 JWT 并存 | 统一客户 token、手机号绑定、登录回跳 |
| 规则说明 | 可复用富文本/说明页 | 未统一 | 支持拍摄须知、预约说明、改期退款说明 |

## 4. Phase 0：基线、文档和资产准备

目标：先固化复刻边界和可验收基线，避免后续实现时出现素材侵权、入口遗漏或视觉跑偏。

前端任务：

- 新增 `PRODUCT.md`：记录产品定位、用户角色、V1 范围、非 V1 范围和合规边界。
- 新增 `DESIGN.md`：记录视觉策略、主题 token、图标规范、卡片半径、字体层级、状态色、空状态和加载态规则。
- 形成目标页基线清单：会员中心必须包含头像/登录按钮、订单卡、四个状态入口、六宫格服务入口、底部导航。
- 建立本地素材清单：Logo、banner、样片分类图、门店图、客服二维码、tabBar 图标、空状态图。

后端任务：

- 确认品牌配置、首页装修、门店、商品、客户账号、订单、相册、支付、退款、下载日志相关表是否已经覆盖 V1。
- 标记需要迁移或补字段的内容：门店快照、商品快照、订单可见关系、改期次数、取消退款规则、下载有效期。

验收标准：

- `docs` 中有本计划，根目录有产品/设计上下文文档。
- 每个参考页模块都有本项目对应页面、接口或明确的待建项。
- 素材列表中没有第三方目标页图片、Logo、客服电话和门店数据。

建议验证：

- 人工走查 `docs/mini-program-replication-prd.md` 与本计划的一致性。
- 检查目标页截图基线和本项目页面映射是否一一对应。

## 5. Phase 1：前端壳层与五栏导航

目标：先把用户端从取片工具壳层升级为影楼预约小程序壳层。

前端任务：

- 更新 `src/pages.json`，tabBar 改为五栏：
  - `首页` -> `pages/home/index`
  - `预约` -> `pages/store/list/index`
  - `订单` -> `pages/customer/orders/index`
  - `底片` -> `pages/pickup/albums/index`
  - `我的` -> `pages/my/index`
- 补齐 tabBar 图标资源，放在 `public/icons` 或 uni-app 可识别的静态路径中。
- 修正现有不一致路由：当前 `pages.json` 中存在 `pages/stores/index`，而首页代码跳转使用 `pages/store/list/index`，V1 需要统一。
- 建立复刻主题 class，例如 `replica-page`、`replica-card`、`replica-grid`、`replica-tab-safe-area`，用于预约小程序页面；不要破坏既有 `pages/pickup/*` 取片样式。
- 底部安全区适配 H5、微信小程序、抖音小程序，确保 390x844 视口下底部导航不遮挡内容。

后端任务：

- 无强制后端改动，保持公开接口和客户接口路径稳定。

验收标准：

- H5 五个 tab 可切换。
- 微信小程序构建不报页面注册或图标路径错误。
- 取片详情、预览、结果页仍可通过原路径访问。

建议验证：

- `npm run typecheck`
- `npm run build:h5`
- `npm run build:mp-weixin`

## 6. Phase 2：首页与公开浏览链路

目标：让游客能完成从首页到门店、商品、详情的公开浏览。

前端任务：

- `pages/home/index`：
  - 接入品牌名称、Logo、简介、分享标题、分享图。
  - 接入 banner、服务菜单、样片分类、预约须知。
  - 菜单入口固定支持 `预约时间`、`我的订单`、`拍摄须知`、`门店地址`、`联系客服`、`样片首页`。
  - loading 使用骨架屏，接口失败展示可重试空状态。
- `pages/store/list/index`：
  - 支持门店搜索、营业状态、营业时间、电话、地址、距离、导航、拨号。
  - 未授权定位时按运营排序；授权后支持距离展示和排序。
  - 门店状态至少支持 `OPEN`、`CLOSED`、`PAUSED`、`HIDDEN`。
- `pages/store/products/index`：
  - 支持分类侧栏、商品卡、价格、原价、标签、包含底片/精修数量、空状态。
  - 商品卡点击进入商品详情。
- `pages/product/detail/index`：
  - 展示商品图、标题、副标题、套餐规格、拍摄时长、适用人数、妆造服务、交付周期、退款/改期说明。
  - 未登录可查看公开内容；点击立即预约时触发登录或进入下单确认。

后端任务：

- 复用 `/api/public/brand/{brandCode}`、`/api/public/pages/home`、`/api/public/stores`、`/api/public/stores/{id}/products`、`/api/public/products/{id}`。
- 统一 `getHomeData` 返回结构：前端当前期望 `HomeData`，后端当前 `getHomePage` 返回 `List<HomePageContent>`，需要通过后端适配或前端 normalize 统一。
- 门店商品接口需要返回 `store`、`categories`、`products`，避免前端二次拼装缺失门店标题。

验收标准：

- 游客可完成：首页 -> 门店 -> 商品列表 -> 商品详情。
- 公开页面无登录弹窗阻断。
- 没有门店、没有商品、接口失败均有明确页面状态。

建议验证：

- `npm run test`
- 手动 H5 访问首页、门店列表、商品详情。

## 7. Phase 3：会员中心高保真样板页

目标：优先把 `#/user/center` 对应体验做成 V1 样板页，作为全站视觉和交互基准。

前端任务：

- 重写 `src/pages/my/index.vue`，移除占位提示。
- 未登录态：
  - 顶部头像占位和 `登录` 按钮。
  - `我的订单` 卡片：标题、查看全部订单、四个状态入口。
  - 四个状态入口：`待支付`、`待选片`、`底片`、`已完成`。
  - 六宫格服务入口：`预约时间`、`我的订单`、`拍摄须知`、`门店地址`、`联系客服`、`样片首页`。
  - 底部展示自有品牌技术说明，不使用目标页供应商文案。
- 已登录态：
  - 展示头像、昵称、手机号脱敏、会员身份。
  - 展示订单数量、待支付数量、待选片数量、可下载底片数量。
  - 仍保留与未登录态相同的信息架构，避免登录前后布局跳动过大。
- 建立入口映射表，不在模板中散落硬编码路径：
  - `appointment` -> `pages/store/list/index`
  - `orders` -> `pages/customer/orders/index`
  - `notice` -> 规则说明页
  - `stores` -> `pages/store/list/index`
  - `service` -> 客服能力或客服说明
  - `works` -> 样片分类或首页样片锚点
- 所有按钮都要有 active/disabled/loading 反馈。

后端任务：

- 新增或规范 `GET /api/customer/profile`。
- 新增或规范 `GET /api/customer/orders/summary`，返回待支付、待选片、已完成、可下载底片数量。
- 没有登录时前端不请求客户接口，只显示未登录态。

验收标准：

- 390x844 视口下，会员中心模块顺序、密度、点击路径与参考页一致。
- 登录态和未登录态都可用。
- 所有文案、品牌、图片为自有内容。

建议验证：

- Playwright 截图对比目标页和本地 `pages/my/index`。
- `npm run typecheck`

## 8. Phase 4：登录、订单与支付闭环

目标：形成预约交易主链路。

前端任务：

- 新增客户登录 composable/store：
  - 保存客户 JWT、客户信息、手机号绑定状态。
  - 统一处理 token 过期、登录回跳、授权失败、手机号缺失。
  - 与现有取片手机号 + 取片码登录隔离，避免互相覆盖 storage key。
- `pages/customer/orders/index`：
  - 实现订单状态 tabs：全部、待支付、待确认、已预约、拍摄中、待选片、已完成、售后。
  - 订单卡展示订单号、商品名、门店、预约时间、金额、支付状态、订单状态。
  - 操作按钮：去支付、查看详情、改期、取消、去选片、查看底片。
- 商品详情下单：
  - 选择 SKU、日期、时段、联系人、手机号、备注。
  - 提交前展示预约须知和退款/改期规则。

后端任务：

- `POST /api/customer/orders` 创建订单时补齐：
  - 校验客户身份和手机号绑定。
  - 校验门店、商品、SKU 状态。
  - 校验库存和时段冲突。
  - 写入门店快照、商品快照、SKU 快照、规则快照。
  - 创建排期占位。
  - 创建订单关联相册。
  - 写入操作日志。
- 新增 `POST /api/customer/orders/{id}/pay`：
  - 只允许订单归属客户发起。
  - 只允许待支付订单发起。
  - 创建或复用未过期支付流水，保证幂等。
  - 返回微信支付参数。
- 支付回调：
  - 支持重复回调。
  - 更新支付流水。
  - 更新订单支付状态和订单状态。
  - 记录支付审计。

验收标准：

- 登录客户可创建订单并发起支付。
- 同一门店/资源/时段重复预约会被拦截。
- 客户不能查看或支付他人订单。
- 订单创建后后台可看到订单、排期和相册。

建议验证：

- 后端接口冒烟：下单、重复下单、订单列表、订单详情、支付预下单。
- `npm run test`
- 后端测试或 `mvn test`，以项目实际 Maven 配置为准。

## 9. Phase 5：底片下载与在线选片

目标：把已有取片能力纳入全站 V1 底片 tab，并补齐安全下载和在线选片体验。

前端任务：

- `pages/pickup/albums/index` 作为 `底片` tab：
  - 登录态下展示客户相册。
  - 未登录态引导登录。
  - 空相册展示说明：拍摄完成后门店会开放底片。
- `pages/pickup/detail/index`：
  - 展示相册信息、照片网格、照片状态、已选标识。
  - 支持进入预览。
- `pages/pickup/preview/index`：
  - 支持上一张/下一张、保存/下载、选片/取消选片。
  - 下载失败展示可理解的错误说明。
- 在线选片：
  - 支持套餐内数量、已选数量、加选数量。
  - 提交前二次确认。
  - 提交成功后跳转结果页。

后端任务：

- 客户相册接口继续校验 `customerId` 归属。
- 下载接口从公开 URL 改为短期签名 URL 或后端流式代理。
- 写入 `download_logs`：客户、照片、订单、相册、IP/requestId、下载时间。
- 在线选片提交要校验照片归属、链接状态、过期时间、重复提交。
- 超出套餐数量时计算加片金额，先支持到店支付或待支付状态，在线加片支付可作为 V1.1。

验收标准：

- 客户只能访问自己的相册、照片和下载地址。
- 过期、越权、无照片、下载失败都有明确状态。
- 选片提交后后台可看到已选数量、加选数量、完成时间。

建议验证：

- 现有取片契约测试：`npm test`
- H5 冒烟：`npm run test:h5`
- 权限冒烟：客户 A 请求客户 B 的相册/照片/下载地址必须失败。

## 10. Phase 6：改期取消、退款规则与装修配置

目标：补齐 V1 的售后规则和运营配置第一版。

前端任务：

- 订单详情页展示：
  - 预约信息。
  - 改期入口。
  - 取消入口。
  - 退款/改期规则。
  - 门店联系方式。
- 改期流程：
  - 选择新日期和时段。
  - 展示剩余改期次数和最晚改期时间。
  - 提交后进入待确认或已确认状态，按规则决定。
- 取消流程：
  - 展示预计退款比例和金额。
  - 填写取消原因。
  - 提交后展示退款处理中或已取消。
- 装修配置第一版：
  - 品牌信息。
  - 首页 banner/菜单/样片分类。
  - tabBar 标题和图标。
  - 拍摄须知、预约说明、退款说明。

后端任务：

- 新增 `POST /api/customer/orders/{id}/reschedule`。
- 增强 `POST /api/customer/orders/{id}/cancel`：
  - 不只限制待支付订单。
  - 按拍摄开始时间计算退款比例。
  - 创建退款申请或退款流水。
  - 更新排期状态。
  - 恢复库存或释放资源。
- 规则配置应支持品牌维度，订单创建时保存规则快照。

验收标准：

- 前端展示规则和后端判断一致。
- 不可改期/不可取消时按钮禁用并说明原因。
- 运营可调整基础首页、菜单、导航和说明内容。

建议验证：

- 改期成功、改期次数超限、过最晚改期时间。
- 取消待支付订单、取消已支付订单、取消已拍摄订单。
- 退款比例边界：拍摄前 24h、前 2h、拍摄后。

## 11. Phase 7：联调、测试与发布验收

目标：确保 V1 可以进入真实小程序/H5 验收。

前端验证：

- `npm run typecheck`
- `npm test`
- `npm run build:h5`
- `npm run build:mp-weixin`
- `npm run build:mp-toutiao`，如果抖音小程序仍在 V1 发布范围内

后端验证：

- 客户登录、手机号绑定、公开首页、公开门店、公开商品。
- 下单、重复时段冲突、支付预下单、支付回调幂等。
- 订单列表、订单详情、改期、取消。
- 相册列表、照片列表、下载地址、选片提交。
- 越权访问全部返回 403 或业务错误。

视觉验收：

- 390x844：会员中心、首页、门店列表、商品详情、订单中心、底片中心。
- 375x667：小屏不溢出，按钮文字不截断。
- 430x932：大屏内容宽度受控，不显得稀疏。
- H5 和微信小程序实际预览各至少一轮。

发布检查：

- 微信 request/download/upload 合法域名。
- 支付回调 HTTPS 地址。
- 图片域名或后端图片代理域名。
- 对象存储私有桶和生命周期策略。
- 客服入口、隐私协议、用户协议。
- 错误日志、requestId、支付审计、下载审计。

验收标准：

- 五个 tab 主链路可用。
- 无核心占位页。
- 核心接口有权限校验。
- 自动化验证和人工视觉验收均通过。

## 12. API 与前端类型清单

公开接口：

- `GET /api/public/brand/{brandCode}`
- `GET /api/public/pages/home?brandCode=`
- `GET /api/public/stores?brandCode=&lng=&lat=&keyword=`
- `GET /api/public/stores/{id}/products`
- `GET /api/public/products/{id}`
- `GET /api/public/stores/{id}/slots?date=&productId=`

客户接口：

- `POST /api/customer/auth/wechat-login`
- `POST /api/customer/auth/bind-phone`
- `GET /api/customer/profile`
- `GET /api/customer/orders/summary`
- `POST /api/customer/orders`
- `POST /api/customer/orders/{id}/pay`
- `GET /api/customer/orders`
- `GET /api/customer/orders/{id}`
- `POST /api/customer/orders/{id}/reschedule`
- `POST /api/customer/orders/{id}/cancel`
- `GET /api/customer/albums`
- `GET /api/customer/albums/{id}/photos`
- `GET /api/customer/photos/{id}/download-url`

前端建议新增或规范类型：

- `CustomerProfile`
- `CustomerOrderSummary`
- `CustomerOrder`
- `CustomerOrderStatus`
- `CreateCustomerOrderPayload`
- `CustomerAlbum`
- `CustomerPhoto`
- `SelectionSubmitPayload`
- `DecorationMenuItem`
- `DecorationTabItem`

订单状态统一：

| 后端状态 | 展示文案 | 主要操作 |
| --- | --- | --- |
| `PENDING_PAYMENT` | 待支付 | 去支付、取消 |
| `PENDING_CONFIRM` | 待确认 | 查看详情、联系客服 |
| `CONFIRMED` | 已预约 | 改期、取消、查看详情 |
| `SHOOTING` | 拍摄中 | 查看详情、联系客服 |
| `PENDING_SELECTION` | 待选片 | 去选片、查看底片 |
| `RETOUCHING` | 修图中 | 查看详情、联系客服 |
| `DELIVERED` | 已完成 | 查看底片、下载 |
| `CANCELLED` | 已取消 | 查看详情 |
| `REFUNDING` | 退款中 | 查看退款进度 |
| `REFUNDED` | 已退款 | 查看详情 |

## 13. 数据与迁移清单

V1 必须确认或补充：

- 品牌配置：名称、Logo、简介、主题色、分享信息、说明内容。
- 首页装修：模块类型、排序、图片、跳转类型、跳转目标。
- tabBar 配置：标题、默认图标、选中图标、路径、排序。
- 门店：状态、隐藏标记、地址、坐标、营业时间、电话、客服二维码。
- 商品分类：门店维度排序、显隐、图标。
- 商品/SKU：价格、原价、包含底片数、精修数、拍摄时长、加片单价、库存。
- 客户账号：openid/unionid、手机号、昵称、头像。
- 订单快照：门店、商品、SKU、规则、客户填写信息。
- 排期：门店、资源、日期、时段、状态。
- 相册/照片：订单归属、客户归属、照片状态、文件 key、缩略图 key。
- 支付流水、退款流水、下载日志、操作日志。

## 14. 风险与处理策略

- 合规风险：不得复制目标页素材、文案、商标和真实门店数据；开发环境也应默认使用自有或占位素材。
- 接口结构不一致：前端当前 `HomeData` 与后端首页装修返回可能不一致，优先通过 adapter 层归一化。
- 登录态冲突：取片登录和预约客户登录应使用不同 storage key，避免互相覆盖。
- 支付幂等：同一订单重复点击支付必须复用或关闭旧流水，支付回调必须可重放。
- 下载安全：生产环境不得返回长期公开 URL，必须使用短期签名或后端代理。
- 当前目录不是 Git 仓库：实施前建议初始化版本控制或创建文件级备份，避免覆盖已有工作。

## 15. 推荐执行顺序

1. Phase 0 和 Phase 1 先做，拿到五栏导航和基线文档。
2. Phase 3 紧随其后，把会员中心做成样板页，统一视觉密度。
3. Phase 2 补公开浏览链路，保证游客可完整浏览。
4. Phase 4 打通订单支付闭环。
5. Phase 5 接入底片和选片，强化权限。
6. Phase 6 补售后规则和装修配置。
7. Phase 7 做联调、视觉验收和发布检查。

最小可验收切片建议：

- 切片 A：五栏 tabBar + 会员中心未登录态 + 自有图标。
- 切片 B：首页/门店/商品公开浏览。
- 切片 C：登录 + 创建订单 + 订单列表。
- 切片 D：支付预下单 + 支付回调幂等。
- 切片 E：底片列表 + 照片预览 + 安全下载。
- 切片 F：在线选片 + 提交结果。
- 切片 G：改期取消 + 规则配置。

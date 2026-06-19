# Phase 7 验收收口记录

日期：2026-06-18

## 自动化验证

- 前端类型检查：`npm run typecheck`
- 前端契约测试：`npm test`
- H5 构建：`npm run build:h5`
- 微信小程序构建：`npm run build:mp-weixin`
- 抖音小程序构建：`npm run build:mp-toutiao`
- 后端编译/测试：`mvn test`（在 `backend` 目录执行）

## Phase 6 售后验收切片

- 订单响应必须返回 `refundRule`、`rescheduleRule`、`canReschedule`、`canCancel`、`refundRatio`、`estimatedRefundAmount`。
- 前端订单中心必须展示退款/改期规则，并在不可改期或不可取消时禁用按钮并说明原因。
- 改期提交走 `POST /api/customer/orders/{id}/reschedule`，后端校验归属、次数、最晚改期时间和新时段冲突。
- 取消提交走 `POST /api/customer/orders/{id}/cancel`，待支付订单直接取消，已支付订单进入退款中并创建退款流水。

## 视觉验收视口

- 390x844：首页、门店列表、商品详情、订单中心、底片中心、我的。
- 375x667：小屏按钮文字不截断，售后表单输入框不横向溢出。
- 430x932：内容宽度受控，底部 tabBar 不遮挡主操作。

## 发布检查

- 微信 request/upload/download 合法域名已配置为生产 HTTPS 域名。
- 支付回调地址使用 HTTPS，并能被微信支付平台访问。
- 图片访问使用合法图片域名、短期签名 URL 或后端代理路径。
- 对象存储桶保持私有，生命周期策略覆盖缩略图、预览图和原片。
- 客服入口、隐私协议、用户协议、错误日志、requestId、支付审计、下载审计在发布前完成最后人工确认。

## 剩余人工验收

- 使用微信开发者工具预览 `dist/build/mp-weixin` 并跑一轮预约、支付模拟、改期、取消、底片查看。
- 使用 H5 真实域名跑一轮游客公开浏览、登录后订单列表、售后表单和底片下载。

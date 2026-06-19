# 抖音生活服务团购订单联调 Runbook

更新日期：2026-06-01

## 结论

你截图里的“团购商品/商家下单”属于抖音生活服务商家应用订单链路，不是上一批已接的“服务市场平台应用”。这条链路的目标是：用户在抖音团购页购买测试商品，抖音把支付通知推给影约云，影约云用商家应用 OpenAPI 查询这笔订单状态，再映射为本地预约/核销订单。

更准确地说：这不是只靠个人开发者沙盒就能完整跑通的能力。完整测试需要抖音来客商家主体、生活服务商家应用、测试店铺/商品和对应业务权限；很多入口会要求企业/个体工商户资质、营业执照或已开通抖音来客。当前仓库能先准备接口、脚本、回调和字段映射；真实创建团购订单和查到订单状态，需要商家侧或具备资质的测试商家侧配合。

## 链路区别

| 场景 | 当前项目状态 | 说明 |
| --- | --- | --- |
| 服务市场平台应用 | 已接入 client_token、已购状态、购买明细、webhook 占位 | 面向“商家购买我们的 SaaS 服务”。 |
| 生活服务团购订单 | 本文新增联调步骤和 smoke 脚本 | 面向“客户在抖音团购/店铺下单照相套餐”。 |

生活服务团购不是由影约云后端直接创建真实订单。测试时先在抖音测试店铺/测试商品里由测试用户下单，平台产生订单后，我们再收通知和查状态。

## 商家需要提供

| 数据 | 用途 | 备注 |
| --- | --- | --- |
| 抖音来客商家账号 | 店铺、商品、订单归属 | 生活服务订单最终属于来客商家，不属于普通小程序沙盒。 |
| 营业执照/主体资质 | 开通生活服务商家能力 | 企业或个体工商户通常需要先完成资质认证。 |
| 生活服务商家应用 `client_key` | 换 `client_access_token` | 和小程序沙盒 AppID 可能不是同一个。 |
| 生活服务商家应用 `client_secret` | 换 `client_access_token` | 只能放环境变量/密钥管理，不提交 Git。 |
| `account_id` | 请求头 `Rpc-Transit-Life-Account` | 表示授权/绑定的商家账号。 |
| 测试店铺 | 生成测试商品和测试订单 | 需要在抖音开放平台/生活服务测试配置里添加。 |
| 测试用户 | 在抖音端购买测试商品 | 用于产生真实测试订单。 |
| 测试商品/团购套餐 | 用户下单入口 | 最好先准备一个低价或沙盒商品。 |
| `order_id` 或 `out_order_no` | 商家端查询订单状态 | 支付通知回调里会拿到，或从测试订单后台复制。 |
| 支付通知回调 URL | 接收订单支付通知 | 正式联调需要 HTTPS 公网域名。 |
| 业务权限 scope | 调用生活服务订单接口 | 至少要具备生活服务订单/核销相关权限。 |

## 测试环境操作

1. 先确认主体：是否有抖音来客商家账号、营业执照/主体认证、可用门店。
2. 在抖音开放平台创建或绑定“生活服务商家应用”。
3. 让生活服务商家应用绑定测试店铺/测试商家，确认权限包含订单查询、订单通知、团购核销或预约品相关能力。
4. 配置订单支付通知回调地址，例如：`https://你的域名/yy/channel/DOUYIN_LIFE/webhook`。
5. 在抖音来客或测试店铺侧创建一个测试团购商品/套餐。
6. 测试用户从抖音端进入商品页并完成下单/支付。
7. 从支付通知、来客商家后台、测试后台或开放平台工具拿到 `order_id` / `out_order_no`。
8. 运行本仓库 smoke 脚本查询订单状态。
9. 确认订单状态后，再映射到 `yy_channel_order_mapping` 和本地预约订单。

如果现在没有营业执照或抖音来客商家主体，只能先完成：应用资料梳理、接口代码、回调地址、字段映射、脚本准备；不能凭普通小程序沙盒生成真实生活服务团购订单。

## 本地命令行联调

PowerShell 当前窗口设置：

```powershell
$env:DOUYIN_LIFE_BASE_URL="https://open.douyin.com"
$env:DOUYIN_LIFE_CLIENT_KEY="<生活服务商家应用 client_key>"
$env:DOUYIN_LIFE_CLIENT_SECRET="<生活服务商家应用 client_secret>"
$env:DOUYIN_LIFE_ACCOUNT_ID="<商家 account_id>"
$env:DOUYIN_LIFE_ORDER_ID="<测试订单 order_id>"
```

执行：

```powershell
.\tools\douyin-life-order-smoke.ps1
```

也可以按外部订单号查：

```powershell
$env:DOUYIN_LIFE_OUT_ORDER_NO="<测试订单 out_order_no>"
.\tools\douyin-life-order-smoke.ps1
```

需要看脱敏后的原始响应：

```powershell
.\tools\douyin-life-order-smoke.ps1 -ShowRaw
```

如果联调测试数据要求带测试数据头：

```powershell
.\tools\douyin-life-order-smoke.ps1 -UseTestDataHeader
```

## 接口落点

| 动作 | 平台接口/机制 | 本地动作 |
| --- | --- | --- |
| 获取 token | `POST /oauth/client_token/` | 用生活服务商家应用 `client_key/client_secret` 换 token。 |
| 用户下单 | 抖音测试店铺/测试商品 | 用户侧完成，不由影约云直接造真实订单。 |
| 支付通知 | 订单支付通知 SPI | 影约云接回调，记录订单号、金额、状态和原始 payload。 |
| 商家查单 | `GET /goodlife/v1/trade/order/query/` | 带 `access-token` 和 `Rpc-Transit-Life-Account` 查询订单状态。 |
| 本地映射 | `yy_channel_order_mapping` | 外部订单映射到本地预约/核销单。 |

## 下一步开发项

1. 新增 `DOUYIN_LIFE` 渠道适配器，避免和 `DOUYIN` 服务市场逻辑混用。
2. 新增后台页面：抖音生活服务订单联调。
3. 新增 webhook：接收订单支付通知，并写入同步日志。
4. 查询订单成功后落库 `yy_channel_order_mapping`。
5. 根据订单状态判断是否生成本地预约单、待服务单或已完成核销记录。

## 验收标准

| 编号 | 验收点 |
| --- | --- |
| DY-LIFE-001 | 能用生活服务 `client_key/client_secret` 获取 token。 |
| DY-LIFE-002 | 测试用户能在测试店铺创建一笔团购订单。 |
| DY-LIFE-003 | 支付通知能被影约云接收并记录原始 payload。 |
| DY-LIFE-004 | 能通过 `order_id/out_order_no` 查询订单状态。 |
| DY-LIFE-005 | 查询到“已结束/已完成/已核销”等状态后，本地订单能同步为对应状态。 |
| DY-LIFE-006 | token、手机号、open_id、商家密钥不进入日志、导出文件或 Git。 |

## 参考

- 抖音订单支付通知：`https://developer.open-douyin.com/docs/resource/zh-CN/mini-app/develop/server/locallife/free-group-sol/order-payment-notice`
- 抖音生活服务订单查询：`https://developer.open-douyin.com/docs/resource/zh-CN/local-life/develop/OpenAPI/general-capabilities/order.query/query`
- 抖音生活服务自研商家接入：`https://developer.open-douyin.com/docs/resource/zh-CN/local-life/connect/developer/self-developed-merchant-guide`
- 抖音生活服务测试账号说明：`https://developer.open-douyin.com/docs/resource/zh-CN/local-life/connect/test-accountu-sage-instructions`

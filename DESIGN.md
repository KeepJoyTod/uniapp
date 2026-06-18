---
name: "影约云 mobile-uniapp"
description: "影楼预约、底片下载和在线选片的移动端产品界面系统"
colors:
  ink: "#1f2528"
  muted: "#707a80"
  page-bg: "#f4f7f6"
  warm-page-bg: "#f7f5ef"
  card: "#ffffff"
  accent: "#166b5c"
  accent-deep: "#0c5c52"
  accent-strong: "#0f4f43"
  line: "#e6e0d4"
  cool-line: "#cfd9d7"
  error: "#b85b33"
  error-text: "#9a4e1f"
  warning-bg: "#fffaf2"
typography:
  display:
    fontFamily: "-apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', sans-serif"
    fontSize: "48rpx"
    fontWeight: 800
    lineHeight: 1.12
    letterSpacing: "0"
  title:
    fontFamily: "-apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', sans-serif"
    fontSize: "34rpx"
    fontWeight: 840
    lineHeight: 1.25
    letterSpacing: "0"
  body:
    fontFamily: "-apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', sans-serif"
    fontSize: "24rpx"
    fontWeight: 400
    lineHeight: 1.55
    letterSpacing: "0"
  label:
    fontFamily: "-apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', sans-serif"
    fontSize: "22rpx"
    fontWeight: 700
    lineHeight: 1.35
    letterSpacing: "0"
rounded:
  sm: "14rpx"
  md: "16rpx"
  lg: "22rpx"
  xl: "24rpx"
  pill: "999rpx"
spacing:
  xs: "10rpx"
  sm: "16rpx"
  md: "24rpx"
  lg: "30rpx"
  xl: "48rpx"
components:
  button-primary:
    backgroundColor: "{colors.accent-deep}"
    textColor: "{colors.card}"
    rounded: "{rounded.md}"
    padding: "0 24rpx"
    height: "84rpx"
  button-secondary:
    backgroundColor: "#edf5f3"
    textColor: "#0b4d45"
    rounded: "{rounded.md}"
    padding: "0 24rpx"
    height: "76rpx"
  card-surface:
    backgroundColor: "{colors.card}"
    textColor: "{colors.ink}"
    rounded: "{rounded.lg}"
    padding: "26rpx"
  input:
    backgroundColor: "{colors.card}"
    textColor: "{colors.ink}"
    rounded: "{rounded.md}"
    padding: "20rpx 24rpx"
    height: "88rpx"
---

# Design System: 影约云 mobile-uniapp

## 1. Overview

**Creative North Star: "安静可靠的门店顾问"**

影约云是任务型移动产品，不是品牌大片页面。它需要让客户快速判断门店、套餐、预约时间、订单状态和照片权限，视觉应保持温和、清晰、可扫读。现有代码已经形成浅青灰背景、深松绿色主操作、白色信息面板和紧凑 rpx 层级的方向，后续 V1 页面应延续这套密度。

系统拒绝复制外部目标页的素材与文案，也拒绝落地页式的过度表现。界面要像一个知道流程的门店顾问：给出明确入口、显示关键状态、在错误和空状态里说明下一步。

**Key Characteristics:**
- 以浅青灰页面底和白色表面承载高频任务。
- 深松绿色只用于主操作、选中状态和关键品牌识别。
- 信息卡片紧凑但留足触控空间，优先服务 390x844 移动视口。
- 加载使用骨架屏，空状态和失败状态必须给出可执行下一步。

## 2. Colors

这是一套克制的影楼服务调色板：浅青灰建立信任感，深松绿色表达主行动，暖米色只作为历史取片页面和轻提示的辅助层。

### Primary
- **Deep Studio Green**：主操作、当前 tab、焦点边框和 hero 面板使用 `accent` / `accent-deep`。主色在单屏中应少量出现，承担决策而不是装饰。

### Secondary
- **Warm Alert Clay**：错误、取消、退款和库存不足使用 `error` / `error-text`，避免用红色制造过度紧张。

### Neutral
- **Ink Black**：正文和标题使用 `ink`，确保浅色背景上的可读性。
- **Muted Slate**：次级说明、空状态说明和辅助信息使用 `muted`。
- **Cool Page Mist**：V1 预约小程序页面默认使用 `page-bg`，与现有取片页面保持同一冷静基调。
- **Surface White**：卡片、输入框、订单面板和列表项使用 `card`。
- **Soft Divider**：分割线和输入框边框使用 `cool-line` 或 `line`，避免重边框。

### Named Rules

**The Green Means Action Rule.** 深松绿色只用于主按钮、选中态、焦点和关键品牌块；不要把所有图标、标题和装饰都染成绿色。

**The No Borrowed Brand Rule.** 禁止使用外部参考页 Logo、banner、门店照片、样片、客服二维码、电话和文案；占位素材必须明确标注为自有或待补。

## 3. Typography

**Display Font:** 系统中文无衬线栈  
**Body Font:** 系统中文无衬线栈  
**Label/Mono Font:** 无独立 label/mono 字体

**Character:** 字体系统应稳定、熟悉、低学习成本。V1 不使用装饰字体、手写字体或大幅品牌展示字；客户在手机上看的是流程，不是海报。

### Hierarchy
- **Display**（800，48rpx，1.12）：只用于首页/页面头部的短标题。
- **Headline**（760-840，34-42rpx，1.2-1.3）：用于卡片组标题、订单状态标题、相册标题。
- **Title**（700-820，26-30rpx，1.35）：用于列表项、按钮组和模块标题。
- **Body**（400-650，23-27rpx，1.5-1.6）：用于说明、订单信息、规则文本；长文说明限制在 65-75ch 等效宽度。
- **Label**（700-820，18-22rpx，1.35）：用于 chips、状态标签、字段标签和小型计数。

### Named Rules

**The No Fluid Type Rule.** 产品界面字号使用固定 rpx 层级，不用随视口宽度缩放的 hero 字号。

## 4. Elevation

现有系统是“轻阴影 + tonal layering”的混合策略。普通表面使用白色卡片、细边框和低透明阴影建立层级；深色 hero 面板可以有更明显的品牌色阴影。阴影用于区分可操作表面，不用于制造漂浮卡片堆叠。

### Shadow Vocabulary
- **Surface Lift**（`0 18rpx 48rpx rgba(31, 45, 49, 0.07)`）：普通卡片和列表容器。
- **Brand Lift**（`0 26rpx 70rpx rgba(12, 92, 82, 0.22)`）：深色品牌 hero 或关键状态面板。
- **Primary Button Lift**（`0 16rpx 36rpx rgba(12, 92, 82, 0.18)`）：主按钮默认态。

### Named Rules

**The Surface Has One Job Rule.** 卡片的层级只能来自背景、细边框或轻阴影三者的克制组合；不要叠加厚边框、大阴影和过度圆角。

## 5. Components

### Buttons
- **Shape:** 轻圆角矩形（16rpx），文字居中，最小高度 76-84rpx。
- **Primary:** 深松绿色背景、白字，用于提交、登录、支付、下载等主动作。
- **Hover / Focus:** 小程序以 active 缩放和 disabled 透明度反馈为主；H5 输入焦点使用绿色边框和浅绿色光圈。
- **Secondary / Ghost:** 次按钮使用淡绿色底和深绿字；深色区域内的 ghost 按钮使用半透明白色边框。

### Chips
- **Style:** pill 形（999rpx），淡绿色或中性灰绿底，22rpx 加粗文字。
- **State:** 仅表达状态、分类、轻量筛选，不承担主操作。

### Cards / Containers
- **Corner Style:** 普通卡片 22rpx，品牌 hero 24rpx，内部缩略图 14-20rpx。
- **Background:** 普通内容使用白色或 96% 白；取片预览等沉浸场景使用深色页面。
- **Shadow Strategy:** 默认 Surface Lift；卡片 active 时只调整边框，不新增夸张阴影。
- **Border:** 使用浅冷灰边框，避免有色侧边条。
- **Internal Padding:** 普通卡片 26rpx，页面左右 30rpx。

### Inputs / Fields
- **Style:** 白底、1px 浅冷灰边框、16rpx 圆角、88rpx 最小高度。
- **Focus:** 边框切换为深松绿色，并加 6rpx 低透明绿色焦点环。
- **Error / Disabled:** 错误使用暖棕边框和浅暖底；禁用使用透明度下降，不改变布局尺寸。

### Navigation
- **Style:** 底部 tabBar 使用白底、灰色默认文字、深松绿色选中态。V1 目标是五栏：首页、预约、订单、底片、我的。底部内容必须预留 `env(safe-area-inset-bottom)`。

### Skeleton And Empty States
- **Skeleton:** 使用圆角线条和块状骨架，不使用居中大 spinner。
- **Empty:** 空状态必须写明原因和下一步，例如“拍摄完成后门店会开放底片”，而不是只写“暂无数据”。

## 6. Do's and Don'ts

### Do:
- **Do** 使用 `page-bg`、`card`、`ink`、`accent-deep` 构成 V1 主界面，保持预约、订单、底片、我的四类任务的一致性。
- **Do** 为所有按钮和入口提供 active/disabled/loading 或等价反馈。
- **Do** 在 390x844、375x667、430x932 视口检查 tabBar 安全区和文字换行。
- **Do** 把接口失败、无权限、过期、空相册、无门店、无商品设计成明确状态。

### Don't:
- **Don't** 使用外部参考页 Logo、图片、门店数据、客服电话、二维码或原文案。
- **Don't** 使用紫蓝渐变、玻璃拟态、手绘 SVG 插画、营销 landing hero 或一屏一个大卡片的装饰套路。
- **Don't** 把所有标题、图标和背景都变成同一种绿色；绿色必须表示行动或选中。
- **Don't** 使用超过 24rpx 的普通卡片圆角，除非是 pill 标签或品牌 hero。
- **Don't** 返回或展示长期公开照片 URL；下载入口必须为短期签名或后端代理策略预留。

-- V2: 品牌公开模型 + 客户账户 + 商品分类/规格 + 支付流水 + 退款流水 + 下载日志

-- ========================
-- 品牌配置
-- ========================
CREATE TABLE brand_configs (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    brand_code      VARCHAR(64)  NOT NULL UNIQUE COMMENT '品牌唯一编码，用于公开 API 路径',
    name            VARCHAR(128) NOT NULL COMMENT '品牌名称',
    logo_url        VARCHAR(512) COMMENT '品牌 Logo',
    description     VARCHAR(1024) COMMENT '品牌简介',
    share_title     VARCHAR(128) COMMENT '分享标题',
    share_image_url VARCHAR(512) COMMENT '分享图标',
    share_desc      VARCHAR(256) COMMENT '分享描述',
    theme_color     VARCHAR(32)  DEFAULT '#166b5c' COMMENT '主题色',
    status          VARCHAR(32)  NOT NULL DEFAULT 'ACTIVE' COMMENT 'ACTIVE / DISABLED',
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '品牌公开配置';

-- ========================
-- 首页装修模块
-- ========================
CREATE TABLE home_page_contents (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    brand_code  VARCHAR(64)  NOT NULL,
    block_type  VARCHAR(64)  NOT NULL COMMENT 'carousel / cube / image / richtext / menu / sample_category / blank',
    sort_order  INT          NOT NULL DEFAULT 0,
    title       VARCHAR(128) COMMENT '模块标题',
    config_json TEXT         NOT NULL COMMENT '模块内容 JSON（图片列表、链接、富文本等）',
    status      VARCHAR(32)  NOT NULL DEFAULT 'VISIBLE' COMMENT 'VISIBLE / HIDDEN',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_home_brand (brand_code)
) COMMENT '首页装修模块';

-- ========================
-- 客户账户（微信 + 手机号）
-- ========================
CREATE TABLE customer_accounts (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    openid          VARCHAR(128) UNIQUE COMMENT '微信小程序 openid',
    unionid         VARCHAR(128) COMMENT '微信 unionid',
    phone           VARCHAR(20)  COMMENT '手机号（加密存储）',
    phone_hash      VARCHAR(64)  COMMENT '手机号 SHA-256 用于查询',
    nickname        VARCHAR(128) COMMENT '微信昵称',
    avatar_url      VARCHAR(512) COMMENT '微信头像',
    status          VARCHAR(32)  NOT NULL DEFAULT 'ACTIVE' COMMENT 'ACTIVE / DISABLED',
    last_login_at   DATETIME,
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_customer_phone_hash (phone_hash),
    INDEX idx_customer_openid (openid)
) COMMENT '客户账户';

-- ========================
-- 商品分类
-- ========================
CREATE TABLE product_categories (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(128) NOT NULL COMMENT '分类名称',
    icon_url    VARCHAR(512) COMMENT '分类图标',
    sort_order  INT          NOT NULL DEFAULT 0,
    status      VARCHAR(32)  NOT NULL DEFAULT 'ACTIVE' COMMENT 'ACTIVE / HIDDEN',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '商品分类';

-- ========================
-- 商品套餐规格
-- ========================
CREATE TABLE product_skus (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id        BIGINT       NOT NULL COMMENT '关联 product 表',
    sku_name          VARCHAR(128) NOT NULL COMMENT '规格名称',
    price             DECIMAL(10,2) NOT NULL COMMENT '售价',
    original_price    DECIMAL(10,2) COMMENT '原价',
    included_photos   INT          DEFAULT 0 COMMENT '包含底片数',
    included_retouch  INT          DEFAULT 0 COMMENT '包含精修数',
    duration_minutes  INT          DEFAULT 0 COMMENT '拍摄时长（分钟）',
    extra_photo_price DECIMAL(10,2) COMMENT '加片单价',
    stock             INT          DEFAULT -1 COMMENT '库存，-1 为不限',
    status            VARCHAR(32)  NOT NULL DEFAULT 'ACTIVE' COMMENT 'ACTIVE / DISABLED',
    created_at        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_sku_product (product_id)
) COMMENT '商品套餐规格';

-- ========================
-- 支付流水（微信支付）
-- ========================
CREATE TABLE payment_transactions (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id            BIGINT       NOT NULL COMMENT '关联 order 表',
    transaction_no      VARCHAR(128) COMMENT '内部支付单号',
    wechat_transaction_id VARCHAR(128) COMMENT '微信支付订单号',
    amount              DECIMAL(10,2) NOT NULL COMMENT '支付金额',
    channel             VARCHAR(32)  NOT NULL DEFAULT 'WECHAT' COMMENT '支付渠道',
    status              VARCHAR(32)  NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING / SUCCESS / FAILED / REFUNDED',
    openid              VARCHAR(128) COMMENT '支付用户 openid',
    paid_at             DATETIME,
    created_at          DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_payment_order (order_id),
    INDEX idx_payment_txn (wechat_transaction_id)
) COMMENT '支付流水';

-- ========================
-- 退款流水
-- ========================
CREATE TABLE refund_transactions (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id          BIGINT       NOT NULL,
    payment_id        BIGINT       NOT NULL COMMENT '原支付单',
    refund_no         VARCHAR(128) NOT NULL COMMENT '内部退款单号',
    wechat_refund_id  VARCHAR(128) COMMENT '微信退款单号',
    refund_amount     DECIMAL(10,2) NOT NULL,
    refund_ratio      DECIMAL(5,4) COMMENT '退款比例 0~1',
    reason            VARCHAR(512),
    auditor_id        BIGINT       COMMENT '审核人',
    status            VARCHAR(32)  NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING / APPROVED / REJECTED / REFUNDED / FAILED',
    refunded_at       DATETIME,
    created_at        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_refund_order (order_id),
    INDEX idx_refund_payment (payment_id)
) COMMENT '退款流水';

-- ========================
-- 下载日志
-- ========================
CREATE TABLE download_logs (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id   BIGINT       NOT NULL COMMENT '下载客户',
    asset_id      BIGINT       NOT NULL COMMENT '下载照片',
    album_id      BIGINT       NOT NULL,
    order_id      BIGINT       NOT NULL,
    download_url  VARCHAR(512),
    ip_address    VARCHAR(64),
    user_agent    VARCHAR(512),
    downloaded_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_download_customer (customer_id),
    INDEX idx_download_asset (asset_id),
    INDEX idx_download_order (order_id)
) COMMENT '底片下载记录';
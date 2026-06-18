-- V1: 核心实体表（门店、商品、订单、管理员）

-- ========================
-- 门店
-- ========================
CREATE TABLE store (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    name            VARCHAR(128) NOT NULL COMMENT '门店名称',
    address         VARCHAR(256) COMMENT '详细地址',
    province        VARCHAR(32)  COMMENT '省',
    city            VARCHAR(32)  COMMENT '市',
    district        VARCHAR(32)  COMMENT '区',
    phone           VARCHAR(20)  COMMENT '联系电话',
    contact_wechat  VARCHAR(64)  COMMENT '客服微信号',
    longitude       DECIMAL(10,7) COMMENT '经度',
    latitude        DECIMAL(10,7) COMMENT '纬度',
    business_hours  VARCHAR(256) COMMENT '营业时间',
    status          VARCHAR(32)  NOT NULL DEFAULT 'OPEN' COMMENT 'OPEN / CLOSED',
    image_url       VARCHAR(512) COMMENT '门店图片',
    sort_order      INT          NOT NULL DEFAULT 0,
    hidden          BOOLEAN      NOT NULL DEFAULT FALSE COMMENT '是否隐藏',
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '门店';

-- ========================
-- 商品
-- ========================
CREATE TABLE product (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    title       VARCHAR(128) NOT NULL COMMENT '商品标题',
    description VARCHAR(1024) COMMENT '商品描述',
    image_url   VARCHAR(512) COMMENT '商品图片',
    category_id BIGINT       COMMENT '关联 product_category 表',
    store_id    BIGINT       COMMENT '关联 store 表',
    status      VARCHAR(32)  NOT NULL DEFAULT 'ACTIVE' COMMENT 'ACTIVE / DISABLED',
    sort_order  INT          NOT NULL DEFAULT 0,
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_product_store (store_id),
    INDEX idx_product_category (category_id)
) COMMENT '商品';

-- ========================
-- 订单
-- ========================
CREATE TABLE `order` (
    id                      BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_no                VARCHAR(64)  NOT NULL COMMENT '订单编号',
    customer_id             BIGINT       COMMENT '关联 customer_accounts 表',
    store_id                BIGINT       NOT NULL COMMENT '关联 store 表',
    product_id              BIGINT       COMMENT '关联 product 表',
    sku_id                  BIGINT       COMMENT '关联 product_sku 表',
    category_id             BIGINT       COMMENT '关联 product_category 表',
    customer_name           VARCHAR(128) COMMENT '客户姓名',
    customer_phone          VARCHAR(20)  COMMENT '客户手机',
    remark                  TEXT         COMMENT '备注',
    order_status            VARCHAR(32)  NOT NULL DEFAULT 'PENDING_PAYMENT' COMMENT '订单状态',
    pay_status              VARCHAR(32)  DEFAULT 'UNPAID' COMMENT '支付状态',
    pay_amount              DECIMAL(10,2) COMMENT '应付金额',
    appointment_date        DATE         COMMENT '预约日期',
    appointment_time_slot   VARCHAR(64)  COMMENT '预约时段',
    schedule_id             BIGINT       COMMENT '排期 ID',
    album_id                BIGINT       COMMENT '相册 ID',
    channel_type            VARCHAR(32)  DEFAULT 'WECHAT_MINI_APP' COMMENT '渠道',
    cancel_reason           VARCHAR(512) COMMENT '取消原因',
    cancelled_at            DATETIME     COMMENT '取消时间',
    paid_at                 DATETIME     COMMENT '支付时间',
    created_at              DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at              DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_order_customer (customer_id),
    INDEX idx_order_no (order_no)
) COMMENT '订单';

-- ========================
-- 后台管理员
-- ========================
CREATE TABLE admin_user (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    username        VARCHAR(64)  NOT NULL UNIQUE COMMENT '登录用户名',
    password        VARCHAR(128) NOT NULL COMMENT '密码（BCrypt）',
    real_name       VARCHAR(128) COMMENT '真实姓名',
    role            VARCHAR(32)  NOT NULL DEFAULT 'ADMIN' COMMENT '角色',
    status          VARCHAR(32)  NOT NULL DEFAULT 'ACTIVE' COMMENT 'ACTIVE / DISABLED',
    last_login_at   DATETIME     COMMENT '最后登录时间',
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '后台管理员';
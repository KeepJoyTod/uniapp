-- V4: 选片链接 + 选片记录 + 改期申请

-- ========================
-- 选片链接
-- ========================
CREATE TABLE selection_link (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id        BIGINT       NOT NULL COMMENT '关联 order 表',
    album_id        BIGINT       NOT NULL COMMENT '关联 album 表',
    customer_id     BIGINT       NOT NULL COMMENT '关联 customer_accounts 表',
    token           VARCHAR(128) NOT NULL UNIQUE COMMENT '访问 token',
    product_name    VARCHAR(128) COMMENT '商品名称快照',
    included_photos INT          DEFAULT 0 COMMENT '套餐包含底片数',
    included_retouch INT         DEFAULT 0 COMMENT '套餐包含精修数',
    extra_photo_price DECIMAL(10,2) COMMENT '加片单价',
    status          VARCHAR(32)  NOT NULL DEFAULT 'ACTIVE' COMMENT 'ACTIVE / COMPLETED / EXPIRED',
    expire_at       DATETIME     COMMENT '过期时间',
    view_count      INT          DEFAULT 0 COMMENT '访问次数',
    submitted_at    DATETIME     COMMENT '提交时间',
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_sel_token (token),
    INDEX idx_sel_order (order_id),
    INDEX idx_sel_customer (customer_id)
) COMMENT '选片链接';

-- ========================
-- 选片记录（每次提交一条）
-- ========================
CREATE TABLE selection_record (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    link_id         BIGINT       NOT NULL COMMENT '关联 selection_link 表',
    album_id        BIGINT       NOT NULL COMMENT '关联 album 表',
    customer_id     BIGINT       NOT NULL COMMENT '提交人',
    selected_photo_ids TEXT      COMMENT '已选照片 ID 列表（JSON）',
    total_selected  INT          DEFAULT 0 COMMENT '已选数量',
    extra_count     INT          DEFAULT 0 COMMENT '超出套餐数量',
    extra_amount    DECIMAL(10,2) COMMENT '加片费用',
    status          VARCHAR(32)  NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING / CONFIRMED / CANCELLED',
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_selrec_link (link_id),
    INDEX idx_selrec_customer (customer_id)
) COMMENT '选片记录';

-- ========================
-- 改期申请
-- ========================
CREATE TABLE reschedule_request (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id            BIGINT       NOT NULL COMMENT '关联 order 表',
    customer_id         BIGINT       NOT NULL COMMENT '申请人',
    original_date       DATE         NOT NULL COMMENT '原预约日期',
    original_time_slot  VARCHAR(64)  COMMENT '原预约时段',
    new_date            DATE         NOT NULL COMMENT '新预约日期',
    new_time_slot       VARCHAR(64)  COMMENT '新预约时段',
    reason              VARCHAR(512) COMMENT '改期原因',
    status              VARCHAR(32)  NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING / APPROVED / REJECTED',
    auditor_id          BIGINT       COMMENT '审核人',
    audit_remark        VARCHAR(512) COMMENT '审核备注',
    created_at          DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_resch_order (order_id),
    INDEX idx_resch_customer (customer_id)
) COMMENT '改期申请';
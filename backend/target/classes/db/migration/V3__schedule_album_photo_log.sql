-- V3: 排期、相册、照片、操作日志

-- ========================
-- 排期（棚位/时段预约）
-- ========================
CREATE TABLE schedule (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    store_id        BIGINT       NOT NULL COMMENT '关联 store 表',
    order_id        BIGINT       COMMENT '关联 order 表（预留排期独立场景）',
    room_name       VARCHAR(64)  COMMENT '棚位/房间名称',
    photographer     VARCHAR(64)  COMMENT '摄影师',
    stylist         VARCHAR(64)  COMMENT '化妆师',
    schedule_date   DATE         NOT NULL COMMENT '预约日期',
    start_time      TIME         NOT NULL COMMENT '开始时间',
    end_time        TIME         NOT NULL COMMENT '结束时间',
    status          VARCHAR(32)  NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING / CONFIRMED / COMPLETED / CANCELLED',
    remark          VARCHAR(512) COMMENT '备注',
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_schedule_store_date (store_id, schedule_date),
    INDEX idx_schedule_order (order_id),
    INDEX idx_schedule_room_date (room_name, schedule_date)
) COMMENT '排期';

-- ========================
-- 相册（客户拍摄相册）
-- ========================
CREATE TABLE album (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id        BIGINT       NOT NULL COMMENT '关联 order 表',
    customer_id     BIGINT       NOT NULL COMMENT '关联 customer_accounts 表',
    store_id        BIGINT       NOT NULL COMMENT '关联 store 表',
    album_name      VARCHAR(128) COMMENT '相册名称',
    shoot_date      DATE         COMMENT '拍摄日期',
    total_photos    INT          DEFAULT 0 COMMENT '照片总数',
    selected_count  INT          DEFAULT 0 COMMENT '已选数量',
    retouched_count INT          DEFAULT 0 COMMENT '精修数量',
    status          VARCHAR(32)  NOT NULL DEFAULT 'UPLOADING' COMMENT 'UPLOADING / SELECTING / RETOUCHING / DELIVERED / CLOSED',
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_album_order (order_id),
    INDEX idx_album_customer (customer_id)
) COMMENT '相册';

-- ========================
-- 照片（底片）
-- ========================
CREATE TABLE photo (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    album_id        BIGINT       NOT NULL COMMENT '关联 album 表',
    file_key        VARCHAR(512) NOT NULL COMMENT '对象存储 key',
    original_name   VARCHAR(256) COMMENT '原始文件名',
    width           INT          COMMENT '图片宽度',
    height          INT          COMMENT '图片高度',
    file_size       BIGINT       COMMENT '文件大小（字节）',
    thumbnail_key   VARCHAR(512) COMMENT '缩略图 key',
    sort_order      INT          DEFAULT 0 COMMENT '排序',
    selected        BOOLEAN      DEFAULT FALSE COMMENT '客户是否已选',
    retouched       BOOLEAN      DEFAULT FALSE COMMENT '是否已精修',
    retouched_key   VARCHAR(512) COMMENT '精修图 key',
    status          VARCHAR(32)  NOT NULL DEFAULT 'UPLOADED' COMMENT 'UPLOADED / SELECTED / RETOUCHING / RETOUCHED / DELIVERED',
    deleted         BOOLEAN      DEFAULT FALSE COMMENT '软删除',
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_photo_album (album_id),
    INDEX idx_photo_selected (album_id, selected)
) COMMENT '照片';

-- ========================
-- 操作日志
-- ========================
CREATE TABLE operation_log (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    operator_id     BIGINT       COMMENT '操作人 ID',
    operator_name   VARCHAR(128) COMMENT '操作人名称',
    action          VARCHAR(64)  NOT NULL COMMENT '操作类型（ORDER_CREATE / PAY_SUCCESS / PHOTO_UPLOAD 等）',
    target_type     VARCHAR(64)  COMMENT '目标实体类型（ORDER / ALBUM / PHOTO 等）',
    target_id       BIGINT       COMMENT '目标实体 ID',
    detail          TEXT         COMMENT '操作详情 JSON',
    request_id      VARCHAR(128) COMMENT '请求追踪 ID',
    ip_address      VARCHAR(64)  COMMENT '操作 IP',
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_log_operator (operator_id),
    INDEX idx_log_target (target_type, target_id),
    INDEX idx_log_action (action),
    INDEX idx_log_created (created_at)
) COMMENT '操作日志';
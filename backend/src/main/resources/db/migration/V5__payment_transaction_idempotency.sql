-- V5: 支付预下单幂等约束

ALTER TABLE payment_transactions
    ADD UNIQUE INDEX uk_payment_transaction_no (transaction_no);

ALTER TABLE download_logs
    ADD COLUMN request_id VARCHAR(128) COMMENT '请求追踪 ID' AFTER user_agent;

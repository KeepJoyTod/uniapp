package com.amberstudio.customer;

import com.amberstudio.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "refund_transactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RefundTransaction extends BaseEntity {

    @Column(name = "order_id", nullable = false)
    private Long orderId;

    @Column(name = "payment_id", nullable = false)
    private Long paymentId;

    @Column(name = "refund_no", nullable = false, length = 128)
    private String refundNo;

    @Column(name = "wechat_refund_id", length = 128)
    private String wechatRefundId;

    @Column(name = "refund_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal refundAmount;

    @Column(name = "refund_ratio", precision = 5, scale = 4)
    private BigDecimal refundRatio;

    @Column(length = 512)
    private String reason;

    @Column(name = "auditor_id")
    private Long auditorId;

    @Column(nullable = false, length = 32)
    @Builder.Default
    private String status = "PENDING";

    @Column(name = "refunded_at")
    private LocalDateTime refundedAt;
}
package com.amberstudio.customer;

import com.amberstudio.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payment_transactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentTransaction extends BaseEntity {

    @Column(name = "order_id", nullable = false)
    private Long orderId;

    @Column(name = "transaction_no", length = 128)
    private String transactionNo;

    @Column(name = "wechat_transaction_id", length = 128)
    private String wechatTransactionId;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 32)
    @Builder.Default
    private String channel = "WECHAT";

    @Column(nullable = false, length = 32)
    @Builder.Default
    private String status = "PENDING";

    @Column(length = 128)
    private String openid;

    @Column(name = "paid_at")
    private LocalDateTime paidAt;
}
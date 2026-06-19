package com.amberstudio.customer;

import com.amberstudio.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "`order`")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order extends BaseEntity {

    @Column(nullable = false, length = 64)
    private String orderNo;

    @Column(name = "customer_id")
    private Long customerId;

    @Column(name = "store_id", nullable = false)
    private Long storeId;

    @Column(name = "product_id")
    private Long productId;

    @Column(name = "sku_id")
    private Long skuId;

    @Column(name = "category_id")
    private Long categoryId;

    @Column(length = 128)
    private String customerName;

    @Column(length = 20)
    private String customerPhone;

    @Column(columnDefinition = "TEXT")
    private String remark;

    @Column(name = "order_status", nullable = false, length = 32)
    @Builder.Default
    private String orderStatus = "PENDING_PAYMENT";

    @Column(name = "pay_status", length = 32)
    @Builder.Default
    private String payStatus = "UNPAID";

    @Column(name = "pay_amount", precision = 10, scale = 2)
    private BigDecimal payAmount;

    @Column(name = "appointment_date")
    private LocalDate appointmentDate;

    @Column(name = "appointment_time_slot", length = 64)
    private String appointmentTimeSlot;

    @Column(name = "schedule_id")
    private Long scheduleId;

    @Column(name = "album_id")
    private Long albumId;

    @Column(name = "channel_type", length = 32)
    @Builder.Default
    private String channelType = "WECHAT_MINI_APP";

    @Column(name = "cancel_reason", length = 512)
    private String cancelReason;

    @Column(name = "cancelled_at")
    private LocalDateTime cancelledAt;

    @Column(name = "paid_at")
    private LocalDateTime paidAt;
}

package com.amberstudio.customer;

import com.amberstudio.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "reschedule_request")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RescheduleRequest extends BaseEntity {

    @Column(name = "order_id", nullable = false)
    private Long orderId;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Column(name = "original_date", nullable = false)
    private LocalDate originalDate;

    @Column(name = "original_time_slot", length = 64)
    private String originalTimeSlot;

    @Column(name = "new_date", nullable = false)
    private LocalDate newDate;

    @Column(name = "new_time_slot", length = 64)
    private String newTimeSlot;

    @Column(length = 512)
    private String reason;

    @Column(nullable = false, length = 32)
    @Builder.Default
    private String status = "PENDING";

    @Column(name = "auditor_id")
    private Long auditorId;

    @Column(name = "audit_remark", length = 512)
    private String auditRemark;
}
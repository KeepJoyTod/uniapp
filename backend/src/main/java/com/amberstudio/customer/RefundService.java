package com.amberstudio.customer;

import com.amberstudio.common.OperationLog;
import com.amberstudio.common.OperationLogRepository;
import com.amberstudio.wechat.WechatPayService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class RefundService {

    private final RefundTransactionRepository refundRepository;
    private final PaymentTransactionRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final OperationLogRepository logRepository;

    /**
     * 申请退款
     */
    public RefundTransaction requestRefund(Long orderId, Long auditorId, BigDecimal refundAmount,
                                            String reason, BigDecimal refundRatio) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("订单不存在"));

        PaymentTransaction payment = paymentRepository.findByOrderId(orderId).stream()
                .filter(p -> "SUCCESS".equals(p.getStatus()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("未找到成功支付记录"));

        String refundNo = "REF" + System.currentTimeMillis()
                + ThreadLocalRandom.current().nextInt(100000, 999999);

        RefundTransaction refund = RefundTransaction.builder()
                .orderId(orderId)
                .paymentId(payment.getId())
                .refundNo(refundNo)
                .refundAmount(refundAmount)
                .refundRatio(refundRatio)
                .reason(reason)
                .auditorId(auditorId)
                .status("PENDING")
                .build();

        RefundTransaction saved = refundRepository.save(refund);

        // 记录操作日志
        logRepository.save(OperationLog.builder()
                .operatorId(auditorId)
                .operatorName(auditorId == null ? "CUSTOMER" : "ADMIN")
                .action("REFUND_REQUEST")
                .targetType("ORDER")
                .targetId(orderId)
                .detail("{\"refundNo\":\"" + refundNo + "\",\"amount\":" + refundAmount + "}")
                .build());

        return saved;
    }

    /**
     * 审核退款
     */
    public RefundTransaction auditRefund(Long refundId, Long auditorId, boolean approved) {
        RefundTransaction refund = refundRepository.findById(refundId)
                .orElseThrow(() -> new RuntimeException("退款记录不存在"));
        if (!"PENDING".equals(refund.getStatus())) {
            throw new RuntimeException("该退款已处理");
        }

        if (approved) {
            refund.setStatus("REFUNDED");
            refund.setRefundedAt(LocalDateTime.now());
            // 实际调用 WechatPayService 发起退款（此处预留）
            // wechatPayService.refund(refund);
        } else {
            refund.setStatus("REJECTED");
        }
        refund.setAuditorId(auditorId);

        RefundTransaction saved = refundRepository.save(refund);

        logRepository.save(OperationLog.builder()
                .operatorId(auditorId)
                .action(approved ? "REFUND_APPROVED" : "REFUND_REJECTED")
                .targetType("REFUND")
                .targetId(refundId)
                .detail("{\"refundNo\":\"" + refund.getRefundNo() + "\"}")
                .build());

        return saved;
    }
}

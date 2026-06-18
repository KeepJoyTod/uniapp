package com.amberstudio.customer;

import com.amberstudio.common.ApiResponse;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/admin/refunds")
@RequiredArgsConstructor
public class AdminRefundController {

    private final RefundService refundService;
    private final RefundTransactionRepository refundRepository;
    private final PaymentTransactionRepository paymentRepository;

    @GetMapping
    public ApiResponse<List<RefundTransaction>> list(
            @RequestParam(required = false) Long orderId,
            @RequestParam(required = false) String status) {
        if (orderId != null) {
            return ApiResponse.ok(refundRepository.findByOrderIdOrderByCreatedAtDesc(orderId));
        }
        if (status != null && !status.isBlank()) {
            return ApiResponse.ok(refundRepository.findByStatus(status));
        }
        return ApiResponse.ok(refundRepository.findAll());
    }

    @GetMapping("/{id}")
    public ApiResponse<RefundTransaction> get(@PathVariable Long id) {
        return refundRepository.findById(id)
                .map(ApiResponse::ok)
                .orElse(ApiResponse.fail(404, "退款记录不存在"));
    }

    @PostMapping("/request")
    public ApiResponse<RefundTransaction> requestRefund(@RequestBody RefundReq req) {
        try {
            RefundTransaction result = refundService.requestRefund(
                    req.getOrderId(), req.getAuditorId(), req.getRefundAmount(),
                    req.getReason(), req.getRefundRatio());
            return ApiResponse.ok(result);
        } catch (RuntimeException e) {
            return ApiResponse.fail(400, e.getMessage());
        }
    }

    @PostMapping("/{id}/audit")
    public ApiResponse<RefundTransaction> auditRefund(
            @PathVariable Long id,
            @RequestBody AuditReq req) {
        try {
            RefundTransaction result = refundService.auditRefund(id, req.getAuditorId(), req.getApproved());
            return ApiResponse.ok(result);
        } catch (RuntimeException e) {
            return ApiResponse.fail(400, e.getMessage());
        }
    }

    @GetMapping("/payments")
    public ApiResponse<List<PaymentTransaction>> listPayments(@RequestParam Long orderId) {
        return ApiResponse.ok(paymentRepository.findByOrderId(orderId));
    }

    @Data
    public static class RefundReq {
        private Long orderId;
        private Long auditorId;
        private BigDecimal refundAmount;
        private String reason;
        private BigDecimal refundRatio;
    }

    @Data
    public static class AuditReq {
        private Long auditorId;
        private Boolean approved;
    }
}

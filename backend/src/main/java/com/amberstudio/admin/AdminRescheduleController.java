package com.amberstudio.customer;

import com.amberstudio.common.ApiResponse;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/reschedule")
@RequiredArgsConstructor
public class AdminRescheduleController {

    private final RescheduleService rescheduleService;
    private final RescheduleRequestRepository rescheduleRequestRepository;

    @GetMapping
    public ApiResponse<List<RescheduleRequest>> list(
            @RequestParam(required = false) String status) {
        if (status != null && !status.isBlank()) {
            return ApiResponse.ok(rescheduleRequestRepository.findByStatus(status));
        }
        return ApiResponse.ok(rescheduleRequestRepository.findAll());
    }

    @GetMapping("/{id}")
    public ApiResponse<RescheduleRequest> get(@PathVariable Long id) {
        return rescheduleRequestRepository.findById(id)
                .map(ApiResponse::ok)
                .orElse(ApiResponse.fail(404, "改期申请不存在"));
    }

    @PostMapping("/{id}/audit")
    public ApiResponse<RescheduleRequest> audit(
            @PathVariable Long id,
            @RequestBody AuditReq req) {
        try {
            RescheduleRequest result = rescheduleService.audit(
                    id, req.getAuditorId(), req.getApproved(), req.getAuditRemark());
            return ApiResponse.ok(result);
        } catch (RuntimeException e) {
            return ApiResponse.fail(400, e.getMessage());
        }
    }

    @Data
    public static class AuditReq {
        private Long auditorId;
        private Boolean approved;
        private String auditRemark;
    }
}
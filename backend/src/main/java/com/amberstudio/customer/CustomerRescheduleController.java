package com.amberstudio.customer;

import com.amberstudio.common.ApiResponse;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/customer/orders")
@RequiredArgsConstructor
public class CustomerRescheduleController {

    private final RescheduleService rescheduleService;

    /**
     * 客户提交改期申请
     */
    @PostMapping("/{id}/reschedule")
    public ApiResponse<RescheduleRequest> submitReschedule(
            @RequestHeader("X-Customer-Id") Long customerId,
            @PathVariable Long id,
            @RequestBody RescheduleReq req) {
        try {
            RescheduleRequest result = rescheduleService.submit(
                    customerId, id, req.getNewDate(), req.getNewTimeSlot(), req.getReason());
            return ApiResponse.ok(result);
        } catch (RuntimeException e) {
            return ApiResponse.fail(400, e.getMessage());
        }
    }

    /**
     * 客户改期历史
     */
    @GetMapping("/{id}/reschedule")
    public ApiResponse<List<RescheduleRequest>> getRescheduleHistory(
            @RequestHeader("X-Customer-Id") Long customerId,
            @PathVariable Long id) {
        try {
            return ApiResponse.ok(rescheduleService.history(customerId, id));
        } catch (RuntimeException e) {
            return ApiResponse.fail(403, e.getMessage());
        }
    }

    @Data
    public static class RescheduleReq {
        private LocalDate newDate;
        private String newTimeSlot;
        private String reason;
    }
}

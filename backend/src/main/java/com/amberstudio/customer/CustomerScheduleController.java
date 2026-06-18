package com.amberstudio.customer;

import com.amberstudio.common.ApiResponse;
import com.amberstudio.schedule.ScheduleService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/customer/schedules")
@RequiredArgsConstructor
public class CustomerScheduleController {

    private final ScheduleService scheduleService;

    /**
     * 查询指定门店指定日期的可预约时段
     */
    @GetMapping("/slots")
    public ApiResponse<List<ScheduleService.TimeSlot>> getAvailableSlots(
            @RequestParam Long storeId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ApiResponse.ok(scheduleService.getAvailableSlots(storeId, date));
    }
}
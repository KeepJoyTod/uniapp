package com.amberstudio.admin;

import com.amberstudio.common.ApiResponse;
import com.amberstudio.schedule.Schedule;
import com.amberstudio.schedule.ScheduleRepository;
import com.amberstudio.schedule.ScheduleService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/admin/schedules")
@RequiredArgsConstructor
public class AdminScheduleController {

    private final ScheduleRepository scheduleRepository;
    private final ScheduleService scheduleService;

    @GetMapping
    public ApiResponse<List<Schedule>> list(
            @RequestParam Long storeId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ApiResponse.ok(
                scheduleRepository.findByStoreIdAndScheduleDateAndStatusNot(storeId, date, "CANCELLED"));
    }

    @GetMapping("/range")
    public ApiResponse<List<Schedule>> listRange(
            @RequestParam Long storeId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return ApiResponse.ok(
                scheduleRepository.findByStoreIdAndScheduleDateBetweenAndStatusNot(storeId, start, end, "CANCELLED"));
    }

    @GetMapping("/{id}")
    public ApiResponse<Schedule> get(@PathVariable Long id) {
        return scheduleRepository.findById(id)
                .map(ApiResponse::ok)
                .orElse(ApiResponse.fail(404, "排期不存在"));
    }

    @PostMapping
    public ApiResponse<Schedule> create(@RequestBody Schedule schedule) {
        return ApiResponse.ok(scheduleService.create(schedule));
    }

    @PutMapping("/{id}")
    public ApiResponse<Schedule> update(@PathVariable Long id, @RequestBody Schedule schedule) {
        Schedule existing = scheduleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("排期不存在"));
        existing.setRoomName(schedule.getRoomName());
        existing.setPhotographer(schedule.getPhotographer());
        existing.setStylist(schedule.getStylist());
        existing.setStartTime(schedule.getStartTime());
        existing.setEndTime(schedule.getEndTime());
        existing.setRemark(schedule.getRemark());
        return ApiResponse.ok(scheduleRepository.save(existing));
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<Schedule> updateStatus(@PathVariable Long id, @RequestBody StatusReq req) {
        return ApiResponse.ok(scheduleService.updateStatus(id, req.getStatus()));
    }

    @Data
    public static class StatusReq { private String status; }
}
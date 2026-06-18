package com.amberstudio.schedule;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ScheduleService {

    private final ScheduleRepository scheduleRepository;

    /**
     * 查询指定日期的可用时段（排除已占用时段）
     * 每个时段 30 分钟，营业时间 09:00 ~ 21:00
     */
    public List<TimeSlot> getAvailableSlots(Long storeId, LocalDate date) {
        List<Schedule> occupied = scheduleRepository.findByStoreIdAndScheduleDateAndStatusNot(
                storeId, date, "CANCELLED");

        LocalTime open = LocalTime.of(9, 0);
        LocalTime close = LocalTime.of(21, 0);
        List<TimeSlot> all = new ArrayList<>();

        LocalTime cursor = open;
        while (cursor.plusMinutes(30).isBefore(close) || cursor.plusMinutes(30).equals(close)) {
            LocalTime start = cursor;
            LocalTime end = cursor.plusMinutes(30);
            boolean available = occupied.stream().noneMatch(s ->
                    s.getStartTime().isBefore(end) && s.getEndTime().isAfter(start));
            all.add(new TimeSlot(start, end, available));
            cursor = end;
        }
        return all;
    }

    /**
     * 冲突检测
     */
    public boolean hasConflict(Long storeId, LocalDate date, LocalTime start, LocalTime end) {
        return !scheduleRepository.findConflicts(storeId, date, start, end).isEmpty();
    }

    /**
     * 创建排期
     */
    public Schedule create(Schedule schedule) {
        if (hasConflict(schedule.getStoreId(), schedule.getScheduleDate(),
                schedule.getStartTime(), schedule.getEndTime())) {
            throw new RuntimeException("该时段已被预约，请选择其他时间");
        }
        return scheduleRepository.save(schedule);
    }

    /**
     * 更新排期状态
     */
    public Schedule updateStatus(Long id, String status) {
        Schedule schedule = scheduleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("排期不存在"));
        schedule.setStatus(status);
        return scheduleRepository.save(schedule);
    }

    public record TimeSlot(LocalTime start, LocalTime end, boolean available) {}
}

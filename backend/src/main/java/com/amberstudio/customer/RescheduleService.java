package com.amberstudio.customer;

import com.amberstudio.schedule.Schedule;
import com.amberstudio.schedule.ScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class RescheduleService {

    private final RescheduleRequestRepository rescheduleRequestRepository;
    private final OrderRepository orderRepository;
    private final ScheduleRepository scheduleRepository;

    /**
     * 客户提交改期申请
     */
    public RescheduleRequest submit(Long customerId, Long orderId,
                                     LocalDate newDate, String newTimeSlot, String reason) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("订单不存在"));
        if (!order.getCustomerId().equals(customerId)) {
            throw new RuntimeException("无权操作该订单");
        }

        // 检查新时段冲突
        String[] parts = newTimeSlot != null ? newTimeSlot.split("~") : new String[0];
        if (parts.length == 2) {
            java.time.LocalTime start = java.time.LocalTime.parse(parts[0].trim());
            java.time.LocalTime end = java.time.LocalTime.parse(parts[1].trim());
            if (!scheduleRepository.findConflicts(order.getStoreId(), newDate, start, end).isEmpty()) {
                throw new RuntimeException("新时段已被预约");
            }
        }

        RescheduleRequest req = RescheduleRequest.builder()
                .orderId(orderId)
                .customerId(customerId)
                .originalDate(order.getAppointmentDate())
                .originalTimeSlot(order.getAppointmentTimeSlot())
                .newDate(newDate)
                .newTimeSlot(newTimeSlot)
                .reason(reason)
                .status("PENDING")
                .build();
        return rescheduleRequestRepository.save(req);
    }

    /**
     * 后台审核改期
     */
    public RescheduleRequest audit(Long id, Long auditorId, boolean approved, String remark) {
        RescheduleRequest req = rescheduleRequestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("改期申请不存在"));
        if (!"PENDING".equals(req.getStatus())) {
            throw new RuntimeException("该申请已处理");
        }

        req.setStatus(approved ? "APPROVED" : "REJECTED");
        req.setAuditorId(auditorId);
        req.setAuditRemark(remark);

        if (approved) {
            // 更新订单预约信息
            Order order = orderRepository.findById(req.getOrderId()).orElse(null);
            if (order != null) {
                order.setAppointmentDate(req.getNewDate());
                order.setAppointmentTimeSlot(req.getNewTimeSlot());
                orderRepository.save(order);

                // 更新排期
                scheduleRepository.findByOrderId(req.getOrderId()).stream().findFirst().ifPresent(s -> {
                    s.setScheduleDate(req.getNewDate());
                    if (req.getNewTimeSlot() != null && req.getNewTimeSlot().contains("~")) {
                        String[] t = req.getNewTimeSlot().split("~");
                        s.setStartTime(java.time.LocalTime.parse(t[0].trim()));
                        s.setEndTime(java.time.LocalTime.parse(t[1].trim()));
                    }
                    scheduleRepository.save(s);
                });
            }
        }

        return rescheduleRequestRepository.save(req);
    }
}
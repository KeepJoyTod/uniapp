package com.amberstudio.customer;

import com.amberstudio.order.CustomerOrderAfterSalePolicy;
import com.amberstudio.schedule.Schedule;
import com.amberstudio.schedule.ScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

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

        List<RescheduleRequest> history = rescheduleRequestRepository.findByOrderIdOrderByCreatedAtDesc(orderId);
        int usedCount = (int) history.stream()
                .filter(item -> !"REJECTED".equals(item.getStatus()))
                .count();
        boolean hasPending = history.stream()
                .anyMatch(item -> "PENDING".equals(item.getStatus()));
        CustomerOrderAfterSalePolicy.RescheduleDecision decision =
                CustomerOrderAfterSalePolicy.evaluateReschedule(order, usedCount, hasPending, LocalDateTime.now());
        if (!decision.allowed()) {
            throw new RuntimeException(decision.reason());
        }
        if (newDate == null || newDate.isBefore(LocalDate.now())) {
            throw new RuntimeException("请选择有效改期日期");
        }

        // 检查新时段冲突
        CustomerOrderAfterSalePolicy.TimeRange range = CustomerOrderAfterSalePolicy.parseTimeSlot(newTimeSlot, 30);
        if (!scheduleRepository.findConflicts(order.getStoreId(), newDate, range.start(), range.end()).isEmpty()) {
            throw new RuntimeException("新时段已被预约");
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
        RescheduleRequest saved = rescheduleRequestRepository.save(req);
        if ("CONFIRMED".equals(order.getOrderStatus())) {
            order.setOrderStatus("PENDING_CONFIRM");
            orderRepository.save(order);
        }
        return saved;
    }

    public List<RescheduleRequest> history(Long customerId, Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("订单不存在"));
        if (!order.getCustomerId().equals(customerId)) {
            throw new RuntimeException("无权访问该订单");
        }
        return rescheduleRequestRepository.findByOrderIdOrderByCreatedAtDesc(orderId);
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
                    order.setOrderStatus("CONFIRMED");
                    orderRepository.save(order);

                // 更新排期
                scheduleRepository.findByOrderId(req.getOrderId()).stream().findFirst().ifPresent(s -> {
                    s.setScheduleDate(req.getNewDate());
                    CustomerOrderAfterSalePolicy.TimeRange range =
                            CustomerOrderAfterSalePolicy.parseTimeSlot(req.getNewTimeSlot(), 30);
                    s.setStartTime(range.start());
                    s.setEndTime(range.end());
                    scheduleRepository.save(s);
                });
            }
        }

        return rescheduleRequestRepository.save(req);
    }
}

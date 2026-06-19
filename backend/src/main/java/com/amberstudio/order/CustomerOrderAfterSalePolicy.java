package com.amberstudio.order;

import com.amberstudio.customer.Order;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;

public final class CustomerOrderAfterSalePolicy {

    public static final int MAX_RESCHEDULE_COUNT = 1;
    public static final int RESCHEDULE_DEADLINE_HOURS = 24;
    public static final String RESCHEDULE_RULE =
            "每笔订单最多可自助申请 1 次改期，需在拍摄开始前 24 小时提交；提交后由门店确认新档期。";
    public static final String REFUND_RULE =
            "取消退款按拍摄开始时间计算：24 小时前退 100%，2-24 小时退 50%，2 小时内或拍摄后不支持自动退款。";

    private CustomerOrderAfterSalePolicy() {
    }

    public static RescheduleDecision evaluateReschedule(
            Order order,
            int usedRescheduleCount,
            boolean hasPendingReschedule,
            LocalDateTime now) {
        int remaining = Math.max(0, MAX_RESCHEDULE_COUNT - usedRescheduleCount);
        LocalDateTime appointmentStart = appointmentStart(order);
        LocalDateTime latestTime = appointmentStart == null
                ? null
                : appointmentStart.minusHours(RESCHEDULE_DEADLINE_HOURS);

        if (!"PENDING_CONFIRM".equals(order.getOrderStatus()) && !"CONFIRMED".equals(order.getOrderStatus())) {
            return new RescheduleDecision(false, "当前订单进度不可自助改期", latestTime, remaining);
        }
        if (hasPendingReschedule) {
            return new RescheduleDecision(false, "已有待门店确认的改期申请", latestTime, remaining);
        }
        if (remaining <= 0) {
            return new RescheduleDecision(false, "本单自助改期次数已用完", latestTime, remaining);
        }
        if (appointmentStart == null || latestTime == null) {
            return new RescheduleDecision(false, "订单缺少可判断的预约时间", latestTime, remaining);
        }
        if (!now.isBefore(latestTime)) {
            return new RescheduleDecision(false, "已超过最晚改期时间", latestTime, remaining);
        }
        return new RescheduleDecision(true, "", latestTime, remaining);
    }

    public static CancelDecision evaluateCancel(Order order, LocalDateTime now) {
        BigDecimal refundRatio = refundRatio(order, now);
        BigDecimal estimatedRefundAmount = money(order.getPayAmount()).multiply(refundRatio)
                .setScale(2, RoundingMode.HALF_UP);

        if ("PENDING_PAYMENT".equals(order.getOrderStatus())) {
            return new CancelDecision(true, "", BigDecimal.ZERO, BigDecimal.ZERO);
        }
        if (!"PENDING_CONFIRM".equals(order.getOrderStatus()) && !"CONFIRMED".equals(order.getOrderStatus())) {
            return new CancelDecision(false, "当前订单进度需联系门店处理，暂不支持自助取消", refundRatio, estimatedRefundAmount);
        }
        if (appointmentStart(order) == null) {
            return new CancelDecision(false, "订单缺少可判断的预约时间", refundRatio, estimatedRefundAmount);
        }
        return new CancelDecision(true, "", refundRatio, estimatedRefundAmount);
    }

    public static BigDecimal refundRatio(Order order, LocalDateTime now) {
        if (order == null || !"PAID".equals(order.getPayStatus())) {
            return BigDecimal.ZERO;
        }
        LocalDateTime appointmentStart = appointmentStart(order);
        if (appointmentStart == null) {
            return BigDecimal.ZERO;
        }
        long minutes = Duration.between(now, appointmentStart).toMinutes();
        if (minutes >= 24L * 60L) {
            return new BigDecimal("1.0000");
        }
        if (minutes >= 2L * 60L) {
            return new BigDecimal("0.5000");
        }
        return BigDecimal.ZERO.setScale(4, RoundingMode.UNNECESSARY);
    }

    public static LocalDateTime appointmentStart(Order order) {
        if (order == null || order.getAppointmentDate() == null
                || order.getAppointmentTimeSlot() == null || order.getAppointmentTimeSlot().isBlank()) {
            return null;
        }
        LocalTime start = parseTimeSlot(order.getAppointmentTimeSlot(), 30).start();
        return LocalDateTime.of(order.getAppointmentDate(), start);
    }

    public static TimeRange parseTimeSlot(String timeSlot, Integer durationMinutes) {
        if (timeSlot == null || timeSlot.isBlank()) {
            throw new RuntimeException("请选择预约时段");
        }
        String normalized = timeSlot.trim().replace("—", "-").replace("~", "-");
        String[] parts = normalized.split("-");
        LocalTime start = LocalTime.parse(parts[0].trim());
        LocalTime end;
        if (parts.length > 1 && !parts[1].isBlank()) {
            end = LocalTime.parse(parts[1].trim());
        } else {
            int duration = durationMinutes == null || durationMinutes <= 0 ? 30 : durationMinutes;
            end = start.plusMinutes(duration);
        }
        if (!end.isAfter(start)) {
            throw new RuntimeException("预约时段格式不正确");
        }
        return new TimeRange(start, end);
    }

    private static BigDecimal money(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    public record TimeRange(LocalTime start, LocalTime end) {
    }

    public record RescheduleDecision(
            boolean allowed,
            String reason,
            LocalDateTime latestTime,
            int remainingCount) {
    }

    public record CancelDecision(
            boolean allowed,
            String reason,
            BigDecimal refundRatio,
            BigDecimal estimatedRefundAmount) {
    }
}

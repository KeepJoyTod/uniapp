package com.amberstudio.order;

import com.amberstudio.common.ApiResponse;
import com.amberstudio.common.OperationLog;
import com.amberstudio.common.OperationLogRepository;
import com.amberstudio.brand.Store;
import com.amberstudio.brand.StoreRepository;
import com.amberstudio.customer.Album;
import com.amberstudio.customer.AlbumRepository;
import com.amberstudio.customer.CustomerAccount;
import com.amberstudio.customer.CustomerAccountRepository;
import com.amberstudio.customer.Order;
import com.amberstudio.customer.OrderRepository;
import com.amberstudio.customer.PhotoRepository;
import com.amberstudio.customer.RefundService;
import com.amberstudio.customer.RescheduleRequest;
import com.amberstudio.customer.RescheduleRequestRepository;
import com.amberstudio.product.Product;
import com.amberstudio.product.ProductRepository;
import com.amberstudio.product.ProductSku;
import com.amberstudio.product.ProductSkuRepository;
import com.amberstudio.schedule.Schedule;
import com.amberstudio.schedule.ScheduleService;
import com.amberstudio.selection.SelectionService;
import com.amberstudio.wechat.WechatPayService;
import jakarta.transaction.Transactional;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@RestController
@RequestMapping("/api/customer/orders")
@RequiredArgsConstructor
public class CustomerOrderController {

    private final OrderRepository orderRepository;
    private final CustomerAccountRepository customerAccountRepository;
    private final StoreRepository storeRepository;
    private final ProductRepository productRepository;
    private final ProductSkuRepository productSkuRepository;
    private final ScheduleService scheduleService;
    private final AlbumRepository albumRepository;
    private final PhotoRepository photoRepository;
    private final RescheduleRequestRepository rescheduleRequestRepository;
    private final OperationLogRepository operationLogRepository;
    private final WechatPayService wechatPayService;
    private final SelectionService selectionService;
    private final RefundService refundService;

    /**
     * 创建预约订单
     */
    @PostMapping
    @Transactional
    public ApiResponse<CustomerOrderResponse> createOrder(
            @RequestHeader("X-Customer-Id") Long customerId,
            @RequestHeader(value = "X-Request-Id", required = false) String requestId,
            @RequestBody CreateOrderRequest req) {

        CustomerAccount customer = customerAccountRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("客户账户不存在"));
        if (customer.getPhone() == null || customer.getPhone().isBlank()) {
            return ApiResponse.fail(400, "请先绑定手机号后再预约");
        }
        if (req.getCustomerPhone() == null || req.getCustomerPhone().isBlank()) {
            req.setCustomerPhone(customer.getPhone());
        }
        if (!customer.getPhone().equals(req.getCustomerPhone())) {
            return ApiResponse.fail(400, "预约手机号需与已绑定手机号一致");
        }

        Store store = storeRepository.findById(req.getStoreId())
                .orElseThrow(() -> new RuntimeException("门店不存在"));
        if (Boolean.TRUE.equals(store.getHidden()) || !"OPEN".equals(store.getStatus())) {
            return ApiResponse.fail(400, "当前门店暂不可预约");
        }

        ProductSku sku = productSkuRepository.findById(req.getSkuId())
                .orElseThrow(() -> new RuntimeException("商品规格不存在"));
        if (!"ACTIVE".equals(sku.getStatus())) {
            return ApiResponse.fail(400, "商品规格已下架");
        }
        Product product = productRepository.findById(sku.getProductId())
                .orElseThrow(() -> new RuntimeException("商品不存在"));
        if (!"ACTIVE".equals(product.getStatus())) {
            return ApiResponse.fail(400, "商品已下架");
        }
        if (!store.getId().equals(product.getStoreId()) || !store.getId().equals(req.getStoreId())) {
            return ApiResponse.fail(400, "商品不属于当前门店");
        }

        if (sku.getStock() == 0) {
            return ApiResponse.fail(400, "库存不足");
        }
        CustomerOrderAfterSalePolicy.TimeRange range = CustomerOrderAfterSalePolicy.parseTimeSlot(
                req.getTimeSlot(), sku.getDurationMinutes());
        if (req.getAppointmentDate() == null || req.getAppointmentDate().isBefore(LocalDate.now())) {
            return ApiResponse.fail(400, "请选择有效预约日期");
        }
        if (scheduleService.hasConflict(store.getId(), req.getAppointmentDate(), range.start(), range.end())) {
            return ApiResponse.fail(400, "该时段已被预约，请选择其他时间");
        }

        String orderNo = generateOrderNo();

        Order order = Order.builder()
                .orderNo(orderNo)
                .customerId(customerId)
                .storeId(req.getStoreId())
                .productId(sku.getProductId())
                .skuId(req.getSkuId())
                .categoryId(req.getCategoryId())
                .customerName(req.getCustomerName())
                .customerPhone(req.getCustomerPhone())
                .remark(req.getRemark())
                .orderStatus("PENDING_PAYMENT")
                .payStatus("UNPAID")
                .payAmount(sku.getPrice())
                .appointmentDate(req.getAppointmentDate())
                .appointmentTimeSlot(req.getTimeSlot())
                .channelType("WECHAT_MINI_APP")
                .build();

        Order saved = orderRepository.save(order);
        Schedule schedule = scheduleService.create(Schedule.builder()
                .storeId(store.getId())
                .orderId(saved.getId())
                .scheduleDate(req.getAppointmentDate())
                .startTime(range.start())
                .endTime(range.end())
                .status("PENDING")
                .remark("客户预约订单 " + orderNo)
                .build());
        saved.setScheduleId(schedule.getId());

        // 扣减库存（非 -1 的才扣）
        if (sku.getStock() > 0) {
            sku.setStock(sku.getStock() - 1);
            productSkuRepository.save(sku);
        }

        Album album = albumRepository.save(Album.builder()
                .orderId(saved.getId())
                .customerId(customerId)
                .storeId(store.getId())
                .albumName(product.getTitle() + " - " + orderNo)
                .shootDate(req.getAppointmentDate())
                .status("UPLOADING")
                .build());
        saved.setAlbumId(album.getId());
        saved = orderRepository.save(saved);
        selectionService.generateLink(saved.getId(), album.getId(), customerId, product.getTitle(),
                sku.getIncludedPhotos(), sku.getIncludedRetouch(), sku.getExtraPhotoPrice(), 30);

        writeLog(customerId, "ORDER_CREATE", "ORDER", saved.getId(), requestId,
                "store=" + store.getName() + ", product=" + product.getTitle() + ", sku=" + sku.getSkuName());

        return ApiResponse.ok(toResponse(saved, store, product, sku));
    }

    /**
     * 我的订单列表
     */
    @GetMapping
    public ApiResponse<Page<CustomerOrderResponse>> listOrders(
            @RequestHeader("X-Customer-Id") Long customerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status) {

        Page<Order> orders;
        if (status != null && !status.isBlank()) {
            orders = orderRepository.findByCustomerIdAndOrderStatusOrderByCreatedAtDesc(
                    customerId, status, PageRequest.of(page, size));
        } else {
            orders = orderRepository.findByCustomerIdOrderByCreatedAtDesc(
                    customerId, PageRequest.of(page, size));
        }
        return ApiResponse.ok(orders.map(this::toResponse));
    }

    /**
     * 我的订单统计
     */
    @GetMapping("/summary")
    public ApiResponse<CustomerOrderSummaryResponse> orderSummary(
            @RequestHeader("X-Customer-Id") Long customerId) {
        List<Long> albumIds = albumRepository.findByCustomerId(customerId).stream()
                .map(Album::getId)
                .toList();
        long downloadablePhotoCount = albumIds.isEmpty()
                ? 0
                : photoRepository.countDownloadableByAlbumIds(albumIds);

        CustomerOrderSummaryResponse summary = CustomerOrderSummaryResponse.builder()
                .totalOrders(orderRepository.countByCustomerId(customerId))
                .pendingPaymentCount(orderRepository.countByCustomerIdAndOrderStatus(customerId, "PENDING_PAYMENT"))
                .pendingSelectionCount(orderRepository.countByCustomerIdAndOrderStatus(customerId, "PENDING_SELECTION"))
                .completedCount(orderRepository.countByCustomerIdAndOrderStatus(customerId, "DELIVERED"))
                .downloadablePhotoCount(downloadablePhotoCount)
                .build();
        return ApiResponse.ok(summary);
    }

    /**
     * 订单详情
     */
    @GetMapping("/{id}")
    public ApiResponse<CustomerOrderResponse> getOrder(
            @RequestHeader("X-Customer-Id") Long customerId,
            @PathVariable Long id) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("订单不存在"));

        if (!order.getCustomerId().equals(customerId)) {
            return ApiResponse.fail(403, "无权访问该订单");
        }
        return ApiResponse.ok(toResponse(order));
    }

    /**
     * 发起支付
     */
    @PostMapping("/{id}/pay")
    @Transactional
    public ApiResponse<Map<String, Object>> payOrder(
            @RequestHeader("X-Customer-Id") Long customerId,
            @RequestHeader(value = "X-Request-Id", required = false) String requestId,
            @PathVariable Long id) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("订单不存在"));
        if (!order.getCustomerId().equals(customerId)) {
            return ApiResponse.fail(403, "无权支付该订单");
        }
        if (!"PENDING_PAYMENT".equals(order.getOrderStatus()) || !"UNPAID".equals(order.getPayStatus())) {
            return ApiResponse.fail(400, "当前订单不可发起支付");
        }
        CustomerAccount customer = customerAccountRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("客户账户不存在"));
        Map<String, Object> params = wechatPayService.createOrReusePrepayOrder(order, customer.getOpenid());
        writeLog(customerId, "PAY_PREPAY", "ORDER", order.getId(), requestId,
                "transactionNo=" + params.get("transactionNo"));
        return ApiResponse.ok(params);
    }

    /**
     * 取消订单
     */
    @PostMapping("/{id}/cancel")
    @Transactional
    public ApiResponse<CustomerOrderResponse> cancelOrder(
            @RequestHeader("X-Customer-Id") Long customerId,
            @RequestHeader(value = "X-Request-Id", required = false) String requestId,
            @PathVariable Long id,
            @RequestBody(required = false) CancelOrderRequest req) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("订单不存在"));

        if (!order.getCustomerId().equals(customerId)) {
            return ApiResponse.fail(403, "无权操作该订单");
        }

        CustomerOrderAfterSalePolicy.CancelDecision cancelDecision = CustomerOrderAfterSalePolicy
                .evaluateCancel(order, LocalDateTime.now());
        if (!cancelDecision.allowed()) {
            return ApiResponse.fail(400, cancelDecision.reason());
        }

        boolean paidOrder = "PAID".equals(order.getPayStatus());
        order.setOrderStatus(paidOrder ? "REFUNDING" : "CANCELLED");
        if (paidOrder) {
            order.setPayStatus("REFUNDING");
        }
        order.setCancelReason(req != null ? req.getReason() : null);
        order.setCancelledAt(LocalDateTime.now());

        // 恢复库存
        if (order.getSkuId() != null) {
            productSkuRepository.findById(order.getSkuId()).ifPresent(sku -> {
                if (sku.getStock() >= 0) {
                    sku.setStock(sku.getStock() + 1);
                    productSkuRepository.save(sku);
                }
            });
        }
        if (order.getScheduleId() != null) {
            scheduleService.updateStatus(order.getScheduleId(), "CANCELLED");
        }

        Order saved = orderRepository.save(order);
        if (paidOrder) {
            refundService.requestRefund(
                    saved.getId(),
                    null,
                    cancelDecision.estimatedRefundAmount(),
                    req != null ? req.getReason() : "客户主动取消",
                    cancelDecision.refundRatio());
        }
        writeLog(customerId, "ORDER_CANCEL", "ORDER", saved.getId(), requestId,
                "reason=" + (req != null ? req.getReason() : "")
                        + ", refundRatio=" + cancelDecision.refundRatio()
                        + ", refundAmount=" + cancelDecision.estimatedRefundAmount());
        return ApiResponse.ok(toResponse(saved));
    }

    private CustomerOrderResponse toResponse(Order order) {
        Store store = order.getStoreId() == null ? null : storeRepository.findById(order.getStoreId()).orElse(null);
        Product product = order.getProductId() == null ? null : productRepository.findById(order.getProductId()).orElse(null);
        ProductSku sku = order.getSkuId() == null ? null : productSkuRepository.findById(order.getSkuId()).orElse(null);
        return toResponse(order, store, product, sku);
    }

    private CustomerOrderResponse toResponse(Order order, Store store, Product product, ProductSku sku) {
        List<RescheduleRequest> rescheduleRequests = rescheduleRequestRepository
                .findByOrderIdOrderByCreatedAtDesc(order.getId());
        int usedRescheduleCount = (int) rescheduleRequests.stream()
                .filter(item -> !"REJECTED".equals(item.getStatus()))
                .count();
        boolean hasPendingReschedule = rescheduleRequests.stream()
                .anyMatch(item -> "PENDING".equals(item.getStatus()));
        CustomerOrderAfterSalePolicy.RescheduleDecision rescheduleDecision =
                CustomerOrderAfterSalePolicy.evaluateReschedule(
                        order,
                        usedRescheduleCount,
                        hasPendingReschedule,
                        LocalDateTime.now());
        CustomerOrderAfterSalePolicy.CancelDecision cancelDecision =
                CustomerOrderAfterSalePolicy.evaluateCancel(order, LocalDateTime.now());

        return CustomerOrderResponse.builder()
                .orderId(String.valueOf(order.getId()))
                .id(order.getId())
                .orderNo(order.getOrderNo())
                .storeId(order.getStoreId() == null ? null : String.valueOf(order.getStoreId()))
                .storeName(store == null ? null : store.getName())
                .productId(order.getProductId() == null ? null : String.valueOf(order.getProductId()))
                .productTitle(product == null ? "摄影套餐" : product.getTitle())
                .productImage(product == null ? null : product.getImageUrl())
                .skuId(order.getSkuId() == null ? null : String.valueOf(order.getSkuId()))
                .skuName(sku == null ? null : sku.getSkuName())
                .categoryId(order.getCategoryId() == null ? null : String.valueOf(order.getCategoryId()))
                .customerName(order.getCustomerName())
                .customerPhoneMasked(maskPhone(order.getCustomerPhone()))
                .status(order.getOrderStatus())
                .orderStatus(order.getOrderStatus())
                .statusLabel(statusLabel(order.getOrderStatus()))
                .payStatus(order.getPayStatus())
                .amount(order.getPayAmount())
                .payAmount(order.getPayAmount())
                .appointmentDate(order.getAppointmentDate())
                .appointmentTimeSlot(order.getAppointmentTimeSlot())
                .appointmentTime(formatAppointment(order))
                .createdTime(order.getCreatedAt())
                .createdAt(order.getCreatedAt())
                .albumId(order.getAlbumId() == null ? null : String.valueOf(order.getAlbumId()))
                .scheduleId(order.getScheduleId() == null ? null : String.valueOf(order.getScheduleId()))
                .storePhone(store == null ? null : store.getPhone())
                .storeAddress(store == null ? null : store.getAddress())
                .refundRule(CustomerOrderAfterSalePolicy.REFUND_RULE)
                .rescheduleRule(CustomerOrderAfterSalePolicy.RESCHEDULE_RULE)
                .canReschedule(rescheduleDecision.allowed())
                .rescheduleDisabledReason(rescheduleDecision.reason())
                .rescheduleRemainingCount(rescheduleDecision.remainingCount())
                .latestRescheduleTime(rescheduleDecision.latestTime())
                .canCancel(cancelDecision.allowed())
                .cancelDisabledReason(cancelDecision.reason())
                .refundRatio(cancelDecision.refundRatio())
                .estimatedRefundAmount(cancelDecision.estimatedRefundAmount())
                .build();
    }

    private void writeLog(Long customerId, String action, String targetType, Long targetId, String requestId, String detail) {
        operationLogRepository.save(OperationLog.builder()
                .operatorId(customerId)
                .operatorName("CUSTOMER")
                .action(action)
                .targetType(targetType)
                .targetId(targetId)
                .requestId(requestId)
                .detail(detail)
                .build());
    }

    private String formatAppointment(Order order) {
        if (order.getAppointmentDate() == null) {
            return "";
        }
        return order.getAppointmentDate() + " " + (order.getAppointmentTimeSlot() == null ? "" : order.getAppointmentTimeSlot());
    }

    private String maskPhone(String phone) {
        if (phone == null || phone.length() < 7) {
            return "";
        }
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }

    private String statusLabel(String status) {
        return switch (status == null ? "" : status) {
            case "PENDING_PAYMENT" -> "待支付";
            case "PENDING_CONFIRM" -> "待确认";
            case "CONFIRMED" -> "已预约";
            case "SHOOTING" -> "拍摄中";
            case "PENDING_SELECTION" -> "待选片";
            case "RETOUCHING" -> "修图中";
            case "DELIVERED" -> "已完成";
            case "CANCELLED" -> "已取消";
            case "REFUNDING" -> "退款中";
            case "REFUNDED" -> "已退款";
            default -> status == null ? "" : status;
        };
    }

    private String generateOrderNo() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        int random = ThreadLocalRandom.current().nextInt(100000, 999999);
        return "AS" + date + random;
    }

    @Data
    public static class CreateOrderRequest {
        private Long storeId;
        private Long skuId;
        private Long categoryId;
        private String customerName;
        private String customerPhone;
        private String remark;
        private LocalDate appointmentDate;
        private String timeSlot;
    }

    @Data
    public static class CancelOrderRequest {
        private String reason;
    }

    @Data
    @Builder
    public static class CustomerOrderSummaryResponse {
        private long totalOrders;
        private long pendingPaymentCount;
        private long pendingSelectionCount;
        private long completedCount;
        private long downloadablePhotoCount;
    }

    @Data
    @Builder
    public static class CustomerOrderResponse {
        private String orderId;
        private Long id;
        private String orderNo;
        private String storeId;
        private String storeName;
        private String productId;
        private String productTitle;
        private String productImage;
        private String skuId;
        private String skuName;
        private String categoryId;
        private String customerName;
        private String customerPhoneMasked;
        private String status;
        private String orderStatus;
        private String statusLabel;
        private String payStatus;
        private BigDecimal amount;
        private BigDecimal payAmount;
        private LocalDate appointmentDate;
        private String appointmentTimeSlot;
        private String appointmentTime;
        private LocalDateTime createdTime;
        private LocalDateTime createdAt;
        private String albumId;
        private String scheduleId;
        private String storePhone;
        private String storeAddress;
        private String refundRule;
        private String rescheduleRule;
        private Boolean canReschedule;
        private String rescheduleDisabledReason;
        private Integer rescheduleRemainingCount;
        private LocalDateTime latestRescheduleTime;
        private Boolean canCancel;
        private String cancelDisabledReason;
        private BigDecimal refundRatio;
        private BigDecimal estimatedRefundAmount;
    }
}

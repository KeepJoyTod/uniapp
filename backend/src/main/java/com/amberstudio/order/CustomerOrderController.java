package com.amberstudio.order;

import com.amberstudio.common.ApiResponse;
import com.amberstudio.customer.Album;
import com.amberstudio.customer.AlbumRepository;
import com.amberstudio.customer.Order;
import com.amberstudio.customer.OrderRepository;
import com.amberstudio.customer.PhotoRepository;
import com.amberstudio.product.ProductSku;
import com.amberstudio.product.ProductSkuRepository;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@RestController
@RequestMapping("/api/customer/orders")
@RequiredArgsConstructor
public class CustomerOrderController {

    private final OrderRepository orderRepository;
    private final ProductSkuRepository productSkuRepository;
    private final AlbumRepository albumRepository;
    private final PhotoRepository photoRepository;

    /**
     * 创建预约订单
     */
    @PostMapping
    public ApiResponse<Order> createOrder(
            @RequestHeader("X-Customer-Id") Long customerId,
            @RequestBody CreateOrderRequest req) {

        ProductSku sku = productSkuRepository.findById(req.getSkuId())
                .orElseThrow(() -> new RuntimeException("商品规格不存在"));

        if (sku.getStock() == 0) {
            return ApiResponse.fail(400, "库存不足");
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

        // 扣减库存（非 -1 的才扣）
        if (sku.getStock() > 0) {
            sku.setStock(sku.getStock() - 1);
            productSkuRepository.save(sku);
        }

        return ApiResponse.ok(saved);
    }

    /**
     * 我的订单列表
     */
    @GetMapping
    public ApiResponse<Page<Order>> listOrders(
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
        return ApiResponse.ok(orders);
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
    public ApiResponse<Order> getOrder(
            @RequestHeader("X-Customer-Id") Long customerId,
            @PathVariable Long id) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("订单不存在"));

        if (!order.getCustomerId().equals(customerId)) {
            return ApiResponse.fail(403, "无权访问该订单");
        }
        return ApiResponse.ok(order);
    }

    /**
     * 取消订单
     */
    @PostMapping("/{id}/cancel")
    public ApiResponse<Order> cancelOrder(
            @RequestHeader("X-Customer-Id") Long customerId,
            @PathVariable Long id,
            @RequestBody(required = false) CancelOrderRequest req) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("订单不存在"));

        if (!order.getCustomerId().equals(customerId)) {
            return ApiResponse.fail(403, "无权操作该订单");
        }

        if (!"PENDING_PAYMENT".equals(order.getOrderStatus())) {
            return ApiResponse.fail(400, "当前状态不可取消");
        }

        order.setOrderStatus("CANCELLED");
        order.setCancelReason(req != null ? req.getReason() : null);
        order.setCancelledAt(LocalDateTime.now());

        // 恢复库存
        if (order.getSkuId() != null) {
            productSkuRepository.findById(order.getSkuId()).ifPresent(sku -> {
                if (sku.getStock() > 0) {
                    sku.setStock(sku.getStock() + 1);
                    productSkuRepository.save(sku);
                }
            });
        }

        return ApiResponse.ok(orderRepository.save(order));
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
}

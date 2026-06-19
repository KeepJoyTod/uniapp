package com.amberstudio.wechat;

import com.amberstudio.common.ApiResponse;
import com.amberstudio.customer.Order;
import com.amberstudio.customer.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/wechat/pay")
@RequiredArgsConstructor
public class WechatPayController {

    private final WechatPayService wechatPayService;
    private final OrderRepository orderRepository;

    /**
     * 发起微信支付
     */
    @PostMapping("/prepay")
    public ApiResponse<Map<String, Object>> prepay(
            @RequestHeader("X-Customer-Id") Long customerId,
            @RequestBody PrepayRequest req) {
        Order order = orderRepository.findById(req.getOrderId())
                .orElseThrow(() -> new RuntimeException("订单不存在"));
        if (!order.getCustomerId().equals(customerId)) {
            return ApiResponse.fail(403, "无权支付该订单");
        }
        Map<String, Object> params = wechatPayService.createOrReusePrepayOrder(order, req.getOpenid());
        return ApiResponse.ok(params);
    }

    /**
     * 微信支付结果回调
     */
    @PostMapping("/notify")
    public String notify(@RequestBody String xmlBody) {
        wechatPayService.handlePaymentNotify(xmlBody);
        return "<xml><return_code><![CDATA[SUCCESS]]></return_code><return_msg><![CDATA[OK]]></return_msg></xml>";
    }

    @lombok.Data
    public static class PrepayRequest {
        private Long orderId;
        private String openid;
    }
}

package com.amberstudio.wechat;

import com.amberstudio.common.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/wechat/pay")
@RequiredArgsConstructor
public class WechatPayController {

    private final WechatPayService wechatPayService;

    /**
     * 发起微信支付
     */
    @PostMapping("/prepay")
    public ApiResponse<Map<String, Object>> prepay(
            @RequestHeader("X-Customer-Id") Long customerId,
            @RequestBody PrepayRequest req) {
        Map<String, Object> params = wechatPayService.createPrepayOrder(req.getOrderId(), req.getOpenid());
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
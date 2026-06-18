package com.amberstudio.wechat;

import com.amberstudio.customer.Order;
import com.amberstudio.customer.OrderRepository;
import com.amberstudio.customer.PaymentTransaction;
import com.amberstudio.customer.PaymentTransactionRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class WechatPayService {

    private final PaymentTransactionRepository paymentTransactionRepository;
    private final OrderRepository orderRepository;
    private final WebClient.Builder webClientBuilder;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${wechat.pay.mch-id}")
    private String mchId;

    @Value("${wechat.pay.api-key}")
    private String apiKey;

    @Value("${wechat.pay.notify-url}")
    private String notifyUrl;

    /**
     * 创建预付单，返回小程序调起支付所需参数
     */
    public Map<String, Object> createPrepayOrder(Long orderId, String openid) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("订单不存在"));

        String transactionNo = generateTransactionNo();

        PaymentTransaction txn = PaymentTransaction.builder()
                .orderId(orderId)
                .transactionNo(transactionNo)
                .amount(order.getPayAmount())
                .channel("WECHAT")
                .status("PENDING")
                .openid(openid)
                .build();
        paymentTransactionRepository.save(txn);

        // 简化：实际应调用微信统一下单 API
        // 此处返回模拟的预付参数，供小程序 wx.requestPayment 使用
        String prepayId = "mock_prepay_" + transactionNo;
        String nonceStr = generateNonceStr();
        long timestamp = System.currentTimeMillis() / 1000;
        String packageStr = "prepay_id=" + prepayId;

        String signStr = mchId + "\n" + nonceStr + "\n" + timestamp + "\n" + packageStr + "\n";
        String paySign = hmacSha256(signStr, apiKey);

        return Map.of(
                "timeStamp", String.valueOf(timestamp),
                "nonceStr", nonceStr,
                "package", packageStr,
                "signType", "HMAC-SHA256",
                "paySign", paySign,
                "transactionNo", transactionNo
        );
    }

    /**
     * 处理微信支付回调通知
     */
    public void handlePaymentNotify(String xmlBody) {
        try {
            // 简化解析，生产环境应使用 XML 解析器
            // 此处演示支付成功后的状态流转逻辑
            log.info("收到微信支付回调: {}", xmlBody);

            // 解析出 transaction_no 和 wechat_transaction_id
            // 更新 PaymentTransaction 状态为 SUCCESS
            // 更新 Order 的 payStatus 和 orderStatus
        } catch (Exception e) {
            log.error("处理支付回调异常", e);
            throw new RuntimeException("支付回调处理失败");
        }
    }

    private String generateTransactionNo() {
        String ts = String.valueOf(System.currentTimeMillis());
        int rand = new SecureRandom().nextInt(100000, 999999);
        return "PAY" + ts + rand;
    }

    private String generateNonceStr() {
        byte[] bytes = new byte[16];
        new SecureRandom().nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hmacSha256(String data, String key) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] hash = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
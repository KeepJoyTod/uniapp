package com.amberstudio.wechat;

import com.amberstudio.customer.Order;
import com.amberstudio.customer.OrderRepository;
import com.amberstudio.customer.PaymentTransaction;
import com.amberstudio.customer.PaymentTransactionRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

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
        return createOrReusePrepayOrder(order, openid);
    }

    /**
     * 创建或复用待支付流水，避免客户重复点击支付生成多笔未完成流水。
     */
    public Map<String, Object> createOrReusePrepayOrder(Order order, String openid) {
        if (!"PENDING_PAYMENT".equals(order.getOrderStatus()) || !"UNPAID".equals(order.getPayStatus())) {
            throw new RuntimeException("当前订单不可发起支付");
        }
        PaymentTransaction txn = paymentTransactionRepository
                .findFirstByOrderIdAndStatusOrderByCreatedAtDesc(order.getId(), "PENDING")
                .filter(existing -> existing.getCreatedAt() != null
                        && existing.getCreatedAt().isAfter(LocalDateTime.now().minusMinutes(30)))
                .orElseGet(() -> paymentTransactionRepository.save(PaymentTransaction.builder()
                        .orderId(order.getId())
                        .transactionNo(generateTransactionNo())
                        .amount(order.getPayAmount())
                        .channel("WECHAT")
                        .status("PENDING")
                        .openid(openid)
                        .build()));
        if (openid != null && !openid.isBlank() && (txn.getOpenid() == null || txn.getOpenid().isBlank())) {
            txn.setOpenid(openid);
            txn = paymentTransactionRepository.save(txn);
        }

        // 简化：实际应调用微信统一下单 API
        // 此处返回模拟的预付参数，供小程序 wx.requestPayment 使用
        String prepayId = "mock_prepay_" + txn.getTransactionNo();
        String nonceStr = generateNonceStr();
        long timestamp = System.currentTimeMillis() / 1000;
        String packageStr = "prepay_id=" + prepayId;

        String signStr = mchId + "\n" + nonceStr + "\n" + timestamp + "\n" + packageStr + "\n";
        String paySign = hmacSha256(signStr, apiKey);

        Map<String, Object> params = new LinkedHashMap<>();
        params.put("timeStamp", String.valueOf(timestamp));
        params.put("nonceStr", nonceStr);
        params.put("package", packageStr);
        params.put("signType", "HMAC-SHA256");
        params.put("paySign", paySign);
        params.put("transactionNo", txn.getTransactionNo());
        params.put("orderId", String.valueOf(order.getId()));
        params.put("orderNo", order.getOrderNo());
        params.put("amount", order.getPayAmount());
        return params;
    }

    /**
     * 处理微信支付回调通知
     */
    @Transactional
    public void handlePaymentNotify(String xmlBody) {
        try {
            log.info("收到微信支付回调: {}", xmlBody);
            String transactionNo = extractTag(xmlBody, "out_trade_no");
            if (transactionNo == null) {
                transactionNo = extractTag(xmlBody, "transactionNo");
            }
            if (transactionNo == null) {
                transactionNo = extractMockTransactionNo(xmlBody);
            }
            if (transactionNo == null) {
                throw new RuntimeException("支付回调缺少交易单号");
            }

            PaymentTransaction txn = paymentTransactionRepository.findByTransactionNo(transactionNo)
                    .orElseThrow(() -> new RuntimeException("支付流水不存在"));
            if ("SUCCESS".equals(txn.getStatus())) {
                return;
            }
            txn.setWechatTransactionId(firstNonBlank(
                    extractTag(xmlBody, "transaction_id"),
                    extractTag(xmlBody, "wechatTransactionId")
            ));
            txn.setStatus("SUCCESS");
            txn.setPaidAt(LocalDateTime.now());
            paymentTransactionRepository.save(txn);

            Order order = orderRepository.findById(txn.getOrderId())
                    .orElseThrow(() -> new RuntimeException("订单不存在"));
            order.setPayStatus("PAID");
            order.setOrderStatus("PENDING_CONFIRM");
            order.setPaidAt(txn.getPaidAt());
            orderRepository.save(order);
        } catch (Exception e) {
            log.error("处理支付回调异常", e);
            throw new RuntimeException("支付回调处理失败");
        }
    }

    private String extractTag(String body, String tag) {
        if (body == null || tag == null) {
            return null;
        }
        Pattern pattern = Pattern.compile("<" + Pattern.quote(tag) + ">\\s*(?:<!\\[CDATA\\[)?([^<\\]]+)(?:\\]\\]>)?\\s*</" + Pattern.quote(tag) + ">");
        Matcher matcher = pattern.matcher(body);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }
        return null;
    }

    private String extractMockTransactionNo(String body) {
        if (body == null) {
            return null;
        }
        Matcher matcher = Pattern.compile("PAY\\d{19,}").matcher(body);
        return matcher.find() ? matcher.group() : null;
    }

    private String firstNonBlank(String first, String second) {
        if (first != null && !first.isBlank()) {
            return first;
        }
        return second == null || second.isBlank() ? null : second;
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

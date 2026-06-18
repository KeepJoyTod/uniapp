package com.amberstudio.auth;

import com.amberstudio.common.ApiResponse;
import com.amberstudio.common.JwtUtil;
import com.amberstudio.customer.CustomerAccount;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Map;

@RestController
@RequestMapping("/api/customer/auth")
@RequiredArgsConstructor
public class CustomerAuthController {

    private final WechatAuthService wechatAuthService;
    private final JwtUtil jwtUtil;

    @PostMapping("/wechat-login")
    public ApiResponse<Map<String, Object>> wechatLogin(@RequestBody WechatLoginRequest req) {
        CustomerAccount account = wechatAuthService.loginWithCode(req.getCode());
        String token = jwtUtil.generateCustomerToken(account.getId(), account.getOpenid());
        return ApiResponse.ok(Map.of(
                "token", token,
                "customer", account
        ));
    }

    @PostMapping("/bind-phone")
    public ApiResponse<CustomerAccount> bindPhone(
            @RequestHeader("X-Customer-Id") Long customerId,
            @RequestBody BindPhoneRequest req) {
        String phoneHash = sha256(req.getPhone());
        CustomerAccount account = wechatAuthService.bindPhone(customerId, req.getPhone(), phoneHash);
        return ApiResponse.ok(account);
    }

    private String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Data
    public static class WechatLoginRequest {
        private String code;
    }

    @Data
    public static class BindPhoneRequest {
        private String phone;
        private String verificationCode;
    }
}
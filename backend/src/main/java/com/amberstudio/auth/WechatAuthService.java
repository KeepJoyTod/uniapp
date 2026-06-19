package com.amberstudio.auth;

import com.amberstudio.customer.CustomerAccount;
import com.amberstudio.customer.CustomerAccountRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class WechatAuthService {

    private final CustomerAccountRepository customerAccountRepository;
    private final WebClient.Builder webClientBuilder;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${wechat.mini-app.app-id}")
    private String appId;

    @Value("${wechat.mini-app.app-secret}")
    private String appSecret;

    @Value("${wechat.mini-app.jscode2session-url}")
    private String jscode2SessionUrl;

    /**
     * 微信小程序登录：code 换 openid，查找或创建客户账户
     */
    public CustomerAccount loginWithCode(String code) {
        Map<String, String> sessionResult = code2Session(code);
        String openid = sessionResult.get("openid");
        String unionid = sessionResult.get("unionid");

        Optional<CustomerAccount> existing = customerAccountRepository.findByOpenid(openid);
        CustomerAccount account = existing.orElseGet(() ->
                CustomerAccount.builder()
                        .openid(openid)
                        .unionid(unionid)
                        .status("ACTIVE")
                        .build()
        );

        if (unionid != null) {
            account.setUnionid(unionid);
        }
        account.setLastLoginAt(LocalDateTime.now());
        return customerAccountRepository.save(account);
    }

    /**
     * 绑定手机号
     */
    public CustomerAccount bindPhone(Long customerId, String phone, String phoneHash) {
        CustomerAccount account = customerAccountRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("客户账户不存在"));
        account.setPhone(phone);
        account.setPhoneHash(phoneHash);
        return customerAccountRepository.save(account);
    }

    private Map<String, String> code2Session(String code) {
        if ((appSecret == null || appSecret.isBlank()) && code != null && code.startsWith("h5-dev-")) {
            Map<String, String> result = new HashMap<>();
            result.put("openid", "dev_" + Math.abs(code.hashCode()));
            return result;
        }

        String url = String.format("%s?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code",
                jscode2SessionUrl, appId, appSecret, code);

        try {
            String body = webClientBuilder.build()
                    .get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            JsonNode json = objectMapper.readTree(body);
            Map<String, String> result = new HashMap<>();
            result.put("openid", json.get("openid").asText());
            if (json.has("unionid")) {
                result.put("unionid", json.get("unionid").asText());
            }
            if (json.has("errcode") && json.get("errcode").asInt() != 0) {
                throw new RuntimeException("微信登录失败: " + json.get("errmsg").asText());
            }
            return result;
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("微信登录异常", e);
        }
    }
}

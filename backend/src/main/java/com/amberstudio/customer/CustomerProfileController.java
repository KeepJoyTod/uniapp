package com.amberstudio.customer;

import com.amberstudio.common.ApiResponse;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/customer/profile")
@RequiredArgsConstructor
public class CustomerProfileController {

    private final CustomerAccountRepository customerAccountRepository;

    @GetMapping
    public ApiResponse<CustomerProfileResponse> profile(
            @RequestHeader("X-Customer-Id") Long customerId) {
        CustomerAccount account = customerAccountRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("客户不存在"));
        return ApiResponse.ok(CustomerProfileResponse.from(account));
    }

    @Data
    @Builder
    public static class CustomerProfileResponse {
        private Long id;
        private String openId;
        private String unionId;
        private String phoneMasked;
        private String nickname;
        private String avatarUrl;
        private String memberLevel;
        private LocalDateTime createdAt;

        static CustomerProfileResponse from(CustomerAccount account) {
            return CustomerProfileResponse.builder()
                    .id(account.getId())
                    .openId(account.getOpenid())
                    .unionId(account.getUnionid())
                    .phoneMasked(maskPhone(account.getPhone()))
                    .nickname(account.getNickname())
                    .avatarUrl(account.getAvatarUrl())
                    .memberLevel("普通会员")
                    .createdAt(account.getCreatedAt())
                    .build();
        }

        private static String maskPhone(String phone) {
            if (phone == null || phone.length() < 7) {
                return "手机号未绑定";
            }
            return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
        }
    }
}

package com.amberstudio.customer;

import com.amberstudio.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "customer_accounts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerAccount extends BaseEntity {

    @Column(unique = true, length = 128)
    private String openid;

    @Column(length = 128)
    private String unionid;

    @Column(length = 20)
    private String phone;

    @Column(name = "phone_hash", length = 64)
    private String phoneHash;

    @Column(length = 128)
    private String nickname;

    @Column(length = 512)
    private String avatarUrl;

    @Column(nullable = false, length = 32)
    @Builder.Default
    private String status = "ACTIVE";

    @Column(name = "last_login_at")
    private java.time.LocalDateTime lastLoginAt;
}
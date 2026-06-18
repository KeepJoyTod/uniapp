package com.amberstudio.brand;

import com.amberstudio.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "store")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Store extends BaseEntity {

    @Column(nullable = false, length = 128)
    private String name;

    @Column(length = 256)
    private String address;

    @Column(length = 32)
    private String province;

    @Column(length = 32)
    private String city;

    @Column(length = 32)
    private String district;

    @Column(length = 20)
    private String phone;

    @Column(length = 64)
    private String contactWechat;

    @Column(precision = 10, scale = 7)
    private java.math.BigDecimal longitude;

    @Column(precision = 10, scale = 7)
    private java.math.BigDecimal latitude;

    @Column(length = 256)
    private String businessHours;

    @Column(nullable = false, length = 32)
    @Builder.Default
    private String status = "OPEN";

    @Column(length = 512)
    private String imageUrl;

    @Column(nullable = false)
    @Builder.Default
    private Integer sortOrder = 0;

    @Column(nullable = false)
    @Builder.Default
    private Boolean hidden = false;
}
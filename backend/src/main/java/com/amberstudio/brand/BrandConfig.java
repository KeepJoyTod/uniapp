package com.amberstudio.brand;

import com.amberstudio.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

@Entity
@Table(name = "brand_configs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BrandConfig extends BaseEntity {

    @Column(nullable = false, unique = true, length = 64)
    private String brandCode;

    @Column(nullable = false, length = 128)
    private String name;

    @Column(length = 512)
    private String logoUrl;

    @Column(length = 1024)
    private String description;

    @Column(length = 128)
    private String shareTitle;

    @Column(length = 512)
    private String shareImageUrl;

    @Column(length = 256)
    private String shareDesc;

    @Column(length = 32)
    @Builder.Default
    private String themeColor = "#166b5c";

    @Column(nullable = false, length = 32)
    @Builder.Default
    private String status = "ACTIVE";
}
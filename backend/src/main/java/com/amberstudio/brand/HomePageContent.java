package com.amberstudio.brand;

import com.amberstudio.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "home_page_contents")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HomePageContent extends BaseEntity {

    @Column(name = "brand_code", nullable = false, length = 64)
    private String brandCode;

    @Column(name = "block_type", nullable = false, length = 64)
    private String blockType;

    @Column(name = "sort_order", nullable = false)
    @Builder.Default
    private Integer sortOrder = 0;

    @Column(length = 128)
    private String title;

    @Column(name = "config_json", nullable = false, columnDefinition = "TEXT")
    private String configJson;

    @Column(nullable = false, length = 32)
    @Builder.Default
    private String status = "VISIBLE";
}
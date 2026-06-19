package com.amberstudio.product;

import com.amberstudio.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "product_skus")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductSku extends BaseEntity {

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(name = "sku_name", nullable = false, length = 128)
    private String skuName;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "original_price", precision = 10, scale = 2)
    private BigDecimal originalPrice;

    @Column(name = "included_photos")
    @Builder.Default
    private Integer includedPhotos = 0;

    @Column(name = "included_retouch")
    @Builder.Default
    private Integer includedRetouch = 0;

    @Column(name = "duration_minutes")
    @Builder.Default
    private Integer durationMinutes = 0;

    @Column(name = "extra_photo_price", precision = 10, scale = 2)
    private BigDecimal extraPhotoPrice;

    @Builder.Default
    private Integer stock = -1;

    @Column(nullable = false, length = 32)
    @Builder.Default
    private String status = "ACTIVE";
}

package com.amberstudio.selection;

import com.amberstudio.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "selection_link")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SelectionLink extends BaseEntity {

    @Column(name = "order_id", nullable = false)
    private Long orderId;

    @Column(name = "album_id", nullable = false)
    private Long albumId;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Column(nullable = false, length = 128, unique = true)
    private String token;

    @Column(name = "product_name", length = 128)
    private String productName;

    @Column(name = "included_photos")
    @Builder.Default
    private Integer includedPhotos = 0;

    @Column(name = "included_retouch")
    @Builder.Default
    private Integer includedRetouch = 0;

    @Column(name = "extra_photo_price", precision = 10, scale = 2)
    private BigDecimal extraPhotoPrice;

    @Column(nullable = false, length = 32)
    @Builder.Default
    private String status = "ACTIVE";

    @Column(name = "expire_at")
    private LocalDateTime expireAt;

    @Column(name = "view_count")
    @Builder.Default
    private Integer viewCount = 0;

    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;
}
package com.amberstudio.customer;

import com.amberstudio.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "album")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Album extends BaseEntity {

    @Column(name = "order_id", nullable = false)
    private Long orderId;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Column(name = "store_id", nullable = false)
    private Long storeId;

    @Column(name = "album_name", length = 128)
    private String albumName;

    @Column(name = "shoot_date")
    private LocalDate shootDate;

    @Column(name = "total_photos")
    @Builder.Default
    private Integer totalPhotos = 0;

    @Column(name = "selected_count")
    @Builder.Default
    private Integer selectedCount = 0;

    @Column(name = "retouched_count")
    @Builder.Default
    private Integer retouchedCount = 0;

    @Column(nullable = false, length = 32)
    @Builder.Default
    private String status = "UPLOADING";
}
package com.amberstudio.selection;

import com.amberstudio.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "selection_record")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SelectionRecord extends BaseEntity {

    @Column(name = "link_id", nullable = false)
    private Long linkId;

    @Column(name = "album_id", nullable = false)
    private Long albumId;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Column(name = "selected_photo_ids", columnDefinition = "TEXT")
    private String selectedPhotoIds;

    @Column(name = "total_selected")
    @Builder.Default
    private Integer totalSelected = 0;

    @Column(name = "extra_count")
    @Builder.Default
    private Integer extraCount = 0;

    @Column(name = "extra_amount", precision = 10, scale = 2)
    private BigDecimal extraAmount;

    @Column(nullable = false, length = 32)
    @Builder.Default
    private String status = "PENDING";
}
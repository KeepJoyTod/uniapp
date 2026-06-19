package com.amberstudio.customer;

import com.amberstudio.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "download_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DownloadLog extends BaseEntity {

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Column(name = "asset_id", nullable = false)
    private Long assetId;

    @Column(name = "album_id", nullable = false)
    private Long albumId;

    @Column(name = "order_id", nullable = false)
    private Long orderId;

    @Column(name = "download_url", length = 512)
    private String downloadUrl;

    @Column(name = "ip_address", length = 64)
    private String ipAddress;

    @Column(name = "user_agent", length = 512)
    private String userAgent;

    @Column(name = "request_id", length = 128)
    private String requestId;

    @Column(name = "downloaded_at", nullable = false)
    @Builder.Default
    private LocalDateTime downloadedAt = LocalDateTime.now();
}

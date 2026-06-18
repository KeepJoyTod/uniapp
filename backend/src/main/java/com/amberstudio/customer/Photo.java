package com.amberstudio.customer;

import com.amberstudio.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "photo")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Photo extends BaseEntity {

    @Column(name = "album_id", nullable = false)
    private Long albumId;

    @Column(name = "file_key", nullable = false, length = 512)
    private String fileKey;

    @Column(name = "original_name", length = 256)
    private String originalName;

    @Column
    private Integer width;

    @Column
    private Integer height;

    @Column(name = "file_size")
    private Long fileSize;

    @Column(name = "thumbnail_key", length = 512)
    private String thumbnailKey;

    @Column(name = "sort_order")
    @Builder.Default
    private Integer sortOrder = 0;

    @Column(nullable = false)
    @Builder.Default
    private Boolean selected = false;

    @Column(nullable = false)
    @Builder.Default
    private Boolean retouched = false;

    @Column(name = "retouched_key", length = 512)
    private String retouchedKey;

    @Column(nullable = false, length = 32)
    @Builder.Default
    private String status = "UPLOADED";

    @Column(nullable = false)
    @Builder.Default
    private Boolean deleted = false;
}
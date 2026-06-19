package com.amberstudio.customer;

import com.amberstudio.common.ApiResponse;
import com.amberstudio.file.FileStorageService;
import com.amberstudio.selection.SelectionLink;
import com.amberstudio.selection.SelectionLinkRepository;
import com.amberstudio.selection.SelectionRecord;
import com.amberstudio.selection.SelectionService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/customer/albums")
@RequiredArgsConstructor
public class CustomerAlbumController {

    private final AlbumService albumService;
    private final PhotoRepository photoRepository;
    private final FileStorageService fileStorageService;
    private final DownloadLogRepository downloadLogRepository;
    private final SelectionLinkRepository selectionLinkRepository;
    private final SelectionService selectionService;

    /**
     * 我的相册列表
     */
    @GetMapping
    public ApiResponse<List<CustomerAlbumResponse>> myAlbums(
            @RequestHeader("X-Customer-Id") Long customerId) {
        List<CustomerAlbumResponse> albums = albumService.getCustomerAlbums(customerId).stream()
                .map(album -> toAlbumResponse(album, null))
                .toList();
        return ApiResponse.ok(albums);
    }

    /**
     * 相册详情
     */
    @GetMapping("/{id}")
    public ApiResponse<CustomerAlbumDetailResponse> getAlbum(
            @RequestHeader("X-Customer-Id") Long customerId,
            @PathVariable Long id) {
        Album album = albumService.getAlbum(id);
        if (!album.getCustomerId().equals(customerId)) {
            return ApiResponse.fail(403, "无权访问该相册");
        }
        List<Photo> photos = albumService.getAlbumPhotos(id);
        return ApiResponse.ok(toAlbumDetailResponse(album, photos, findSelectionLink(album, customerId).orElse(null)));
    }

    /**
     * 相册照片列表
     */
    @GetMapping("/{id}/photos")
    public ApiResponse<List<CustomerPhotoResponse>> getPhotos(
            @RequestHeader("X-Customer-Id") Long customerId,
            @PathVariable Long id) {
        Album album = albumService.getAlbum(id);
        if (!album.getCustomerId().equals(customerId)) {
            return ApiResponse.fail(403, "无权访问该相册");
        }
        List<Photo> photos = albumService.getAlbumPhotos(id);
        return ApiResponse.ok(photos.stream().map(this::toPhotoResponse).toList());
    }

    /**
     * 标记照片为已选/取消选择
     */
    @PostMapping("/{albumId}/photos/{photoId}/select")
    public ApiResponse<Void> selectPhoto(
            @RequestHeader("X-Customer-Id") Long customerId,
            @PathVariable Long albumId,
            @PathVariable Long photoId) {
        albumService.selectPhoto(albumId, photoId, customerId);
        return ApiResponse.ok("操作成功", null);
    }

    /**
     * 获取照片下载地址
     */
    @GetMapping("/photos/{photoId}/{kind}-url")
    public ApiResponse<CustomerSignedUrlResponse> getPhotoUrl(
            @RequestHeader("X-Customer-Id") Long customerId,
            @RequestHeader(value = "X-Request-Id", required = false) String requestId,
            @PathVariable Long photoId,
            @PathVariable String kind,
            HttpServletRequest request) {
        Photo photo = photoRepository.findById(photoId)
                .filter(p -> !p.getDeleted())
                .orElse(null);
        if (photo == null) {
            return ApiResponse.fail(404, "照片不存在");
        }

        // 验证归属
        Album album = albumService.getAlbum(photo.getAlbumId());
        if (!album.getCustomerId().equals(customerId)) {
            return ApiResponse.fail(403, "无权访问该照片");
        }

        String fileKey = resolveFileKey(photo, kind);
        int expiresIn = "download".equals(kind) ? 300 : 600;
        String url = fileStorageService.getPresignedUrl(fileKey, expiresIn);
        if ("download".equals(kind)) {
            downloadLogRepository.save(DownloadLog.builder()
                    .customerId(customerId)
                    .assetId(photo.getId())
                    .albumId(album.getId())
                    .orderId(album.getOrderId())
                    .downloadUrl(url)
                    .ipAddress(clientIp(request))
                    .userAgent(request.getHeader("User-Agent"))
                    .requestId(requestId)
                    .build());
        }
        return ApiResponse.ok(CustomerSignedUrlResponse.builder()
                .assetId(String.valueOf(photo.getId()))
                .url(url)
                .expiresIn(expiresIn)
                .expiresAt(LocalDateTime.now().plusSeconds(expiresIn).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                .fileName(photo.getOriginalName())
                .contentType("image/jpeg")
                .build());
    }

    @GetMapping("/photos/{photoId}/download-url")
    public ApiResponse<CustomerSignedUrlResponse> getDownloadUrl(
            @RequestHeader("X-Customer-Id") Long customerId,
            @RequestHeader(value = "X-Request-Id", required = false) String requestId,
            @PathVariable Long photoId,
            HttpServletRequest request) {
        return getPhotoUrl(customerId, requestId, photoId, "download", request);
    }

    /**
     * 在线选片提交。
     */
    @PostMapping("/{albumId}/selection")
    public ApiResponse<CustomerAlbumDetailResponse> submitSelection(
            @RequestHeader("X-Customer-Id") Long customerId,
            @PathVariable Long albumId,
            @RequestBody SelectionSubmitRequest req) {
        Album album = albumService.getAlbum(albumId);
        if (!album.getCustomerId().equals(customerId)) {
            return ApiResponse.fail(403, "无权操作该相册");
        }
        SelectionLink link = findSelectionLink(album, customerId)
                .orElseGet(() -> selectionService.generateLink(
                        album.getOrderId(), album.getId(), customerId, album.getAlbumName(),
                        album.getTotalPhotos(), album.getRetouchedCount(), BigDecimal.ZERO, 30));
        SelectionRecord record = selectionService.submitSelection(
                link.getToken(), parsePhotoIds(req.getAssetIds()), customerId);
        List<Photo> photos = albumService.getAlbumPhotos(albumId);
        CustomerAlbumDetailResponse response = toAlbumDetailResponse(
                albumService.getAlbum(albumId), photos, findSelectionLink(album, customerId).orElse(link));
        response.setLastSelectionSubmitTime(record.getCreatedAt() == null ? null : record.getCreatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        return ApiResponse.ok(response);
    }

    private java.util.Optional<SelectionLink> findSelectionLink(Album album, Long customerId) {
        return selectionLinkRepository.findFirstByAlbumIdAndCustomerIdOrderByCreatedAtDesc(album.getId(), customerId);
    }

    private List<Long> parsePhotoIds(List<String> assetIds) {
        List<Long> ids = new ArrayList<>();
        if (assetIds == null) {
            return ids;
        }
        for (String assetId : assetIds) {
            if (assetId == null || assetId.isBlank()) {
                continue;
            }
            ids.add(Long.parseLong(assetId));
        }
        return ids;
    }

    private String resolveFileKey(Photo photo, String kind) {
        if ("thumbnail".equals(kind)) {
            return photo.getThumbnailKey() == null || photo.getThumbnailKey().isBlank()
                    ? photo.getFileKey()
                    : photo.getThumbnailKey();
        }
        if ("preview".equals(kind)) {
            return photo.getRetouchedKey() == null || photo.getRetouchedKey().isBlank()
                    ? photo.getFileKey()
                    : photo.getRetouchedKey();
        }
        if ("download".equals(kind)) {
            return photo.getRetouchedKey() == null || photo.getRetouchedKey().isBlank()
                    ? photo.getFileKey()
                    : photo.getRetouchedKey();
        }
        throw new RuntimeException("照片地址类型不支持");
    }

    private CustomerAlbumResponse toAlbumResponse(Album album, List<Photo> photos) {
        List<Photo> currentPhotos = photos == null ? albumService.getAlbumPhotos(album.getId()) : photos;
        return CustomerAlbumResponse.builder()
                .albumId(String.valueOf(album.getId()))
                .title(album.getAlbumName())
                .assetCount(currentPhotos.size())
                .coverAssetId(currentPhotos.isEmpty() ? null : String.valueOf(currentPhotos.get(0).getId()))
                .customerName("影约会员")
                .channelType("WECHAT_MINI_APP")
                .status(album.getStatus())
                .expireTime(null)
                .build();
    }

    private CustomerAlbumDetailResponse toAlbumDetailResponse(Album album, List<Photo> photos, SelectionLink link) {
        CustomerAlbumResponse base = toAlbumResponse(album, photos);
        return CustomerAlbumDetailResponse.builder()
                .albumId(base.getAlbumId())
                .title(base.getTitle())
                .expireTime(link == null || link.getExpireAt() == null ? null : link.getExpireAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                .selectionStatus(selectionStatus(album, link))
                .selectedCount(album.getSelectedCount())
                .lastSelectionSubmitTime(link == null || link.getSubmittedAt() == null ? null : link.getSubmittedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                .assets(photos.stream().map(this::toPhotoResponse).toList())
                .build();
    }

    private String selectionStatus(Album album, SelectionLink link) {
        if (link != null && "COMPLETED".equals(link.getStatus())) {
            return "SUBMITTED";
        }
        if ("RETOUCHING".equals(album.getStatus())) {
            return "RETOUCHING";
        }
        if ("DELIVERED".equals(album.getStatus())) {
            return "DELIVERED";
        }
        return "DRAFT";
    }

    private CustomerPhotoResponse toPhotoResponse(Photo photo) {
        return CustomerPhotoResponse.builder()
                .assetId(String.valueOf(photo.getId()))
                .fileName(photo.getOriginalName() == null ? "photo-" + photo.getId() + ".jpg" : photo.getOriginalName())
                .sort(photo.getSortOrder())
                .selected(Boolean.TRUE.equals(photo.getSelected()))
                .status(photo.getStatus())
                .build();
    }

    private String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    @Data
    public static class SelectionSubmitRequest {
        private List<String> assetIds;
    }

    @Data
    @Builder
    public static class CustomerAlbumResponse {
        private String albumId;
        private String title;
        private Integer assetCount;
        private String coverAssetId;
        private String customerName;
        private String channelType;
        private String status;
        private String expireTime;
    }

    @Data
    @Builder
    public static class CustomerAlbumDetailResponse {
        private String albumId;
        private String title;
        private String expireTime;
        private String selectionStatus;
        private Integer selectedCount;
        private String lastSelectionSubmitTime;
        private List<CustomerPhotoResponse> assets;
    }

    @Data
    @Builder
    public static class CustomerPhotoResponse {
        private String assetId;
        private String fileName;
        private Integer sort;
        private Boolean selected;
        private String status;
    }

    @Data
    @Builder
    public static class CustomerSignedUrlResponse {
        private String assetId;
        private String url;
        private Integer expiresIn;
        private String expiresAt;
        private String fileName;
        private String contentType;
    }
}

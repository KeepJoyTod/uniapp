package com.amberstudio.selection;

import com.amberstudio.customer.Album;
import com.amberstudio.customer.AlbumRepository;
import com.amberstudio.customer.Photo;
import com.amberstudio.customer.PhotoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SelectionService {

    private final SelectionLinkRepository linkRepository;
    private final SelectionRecordRepository recordRepository;
    private final AlbumRepository albumRepository;
    private final PhotoRepository photoRepository;

    /**
     * 后台生成选片链接
     */
    public SelectionLink generateLink(Long orderId, Long albumId, Long customerId,
                                       String productName, Integer includedPhotos,
                                       Integer includedRetouch, BigDecimal extraPhotoPrice,
                                       int expireDays) {
        String token = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        LocalDateTime expireAt = LocalDateTime.now().plusDays(expireDays);

        SelectionLink link = SelectionLink.builder()
                .orderId(orderId)
                .albumId(albumId)
                .customerId(customerId)
                .token(token)
                .productName(productName)
                .includedPhotos(includedPhotos != null ? includedPhotos : 0)
                .includedRetouch(includedRetouch != null ? includedRetouch : 0)
                .extraPhotoPrice(extraPhotoPrice)
                .status("ACTIVE")
                .expireAt(expireAt)
                .build();
        return linkRepository.save(link);
    }

    /**
     * 公开访问选片链接 — 递增访问次数
     */
    public SelectionLink openLink(String token) {
        SelectionLink link = linkRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("选片链接不存在"));

        if ("EXPIRED".equals(link.getStatus())) {
            throw new RuntimeException("选片链接已过期");
        }
        if (link.getExpireAt() != null && link.getExpireAt().isBefore(LocalDateTime.now())) {
            link.setStatus("EXPIRED");
            linkRepository.save(link);
            throw new RuntimeException("选片链接已过期");
        }
        if ("COMPLETED".equals(link.getStatus())) {
            throw new RuntimeException("选片已完成");
        }

        link.setViewCount(link.getViewCount() + 1);
        return linkRepository.save(link);
    }

    /**
     * 获取选片页面数据 — 链接信息 + 照片列表
     */
    public SelectionPageData getPageData(String token) {
        SelectionLink link = openLink(token);
        List<Photo> photos = photoRepository.findByAlbumIdAndDeletedFalseOrderBySortOrderAsc(link.getAlbumId());
        return new SelectionPageData(link, photos);
    }

    /**
     * 提交选片
     */
    @Transactional
    public SelectionRecord submitSelection(String token, List<Long> photoIds, Long customerId) {
        SelectionLink link = linkRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("选片链接不存在"));

        if (!"ACTIVE".equals(link.getStatus())) {
            throw new RuntimeException("选片链接不可用");
        }
        if (link.getExpireAt() != null && link.getExpireAt().isBefore(LocalDateTime.now())) {
            link.setStatus("EXPIRED");
            linkRepository.save(link);
            throw new RuntimeException("选片链接已过期");
        }
        if (!link.getCustomerId().equals(customerId)) {
            throw new RuntimeException("无权提交该相册选片");
        }
        if (photoIds == null || photoIds.isEmpty()) {
            throw new RuntimeException("请选择照片后再提交");
        }

        List<Photo> albumPhotos = photoRepository.findByAlbumIdAndDeletedFalseOrderBySortOrderAsc(link.getAlbumId());
        var albumPhotoIds = albumPhotos.stream()
                .map(Photo::getId)
                .collect(java.util.stream.Collectors.toSet());
        boolean hasInvalidPhoto = photoIds.stream().anyMatch(photoId -> !albumPhotoIds.contains(photoId));
        if (hasInvalidPhoto) {
            throw new RuntimeException("选片照片不属于当前相册");
        }
        for (Photo photo : albumPhotos) {
            photo.setSelected(false);
            if ("SELECTED".equals(photo.getStatus())) {
                photo.setStatus("UPLOADED");
            }
            photoRepository.save(photo);
        }

        // 标记照片
        for (Long photoId : photoIds) {
            Photo photo = photoRepository.findById(photoId).orElse(null);
            if (photo != null && photo.getAlbumId().equals(link.getAlbumId())) {
                photo.setSelected(true);
                photo.setStatus("SELECTED");
                photoRepository.save(photo);
            }
        }

        // 统计
        List<Photo> allSelected = photoRepository.findByAlbumIdAndSelectedTrueAndDeletedFalse(link.getAlbumId());
        int totalSelected = allSelected.size();
        int extraCount = Math.max(0, totalSelected - link.getIncludedPhotos());
        BigDecimal extraAmount = BigDecimal.ZERO;
        if (extraCount > 0 && link.getExtraPhotoPrice() != null) {
            extraAmount = link.getExtraPhotoPrice().multiply(BigDecimal.valueOf(extraCount));
        }

        // 更新相册计数
        Album album = albumRepository.findById(link.getAlbumId()).orElse(null);
        if (album != null) {
            album.setSelectedCount(totalSelected);
            albumRepository.save(album);
        }

        // 保存记录
        String photoIdsStr = photoIds.stream().map(String::valueOf).reduce((a, b) -> a + "," + b).orElse("");
        SelectionRecord record = SelectionRecord.builder()
                .linkId(link.getId())
                .albumId(link.getAlbumId())
                .customerId(customerId)
                .selectedPhotoIds(photoIdsStr)
                .totalSelected(totalSelected)
                .extraCount(extraCount)
                .extraAmount(extraAmount)
                .status("CONFIRMED")
                .build();

        // 更新链接状态
        link.setStatus("COMPLETED");
        link.setSubmittedAt(LocalDateTime.now());
        linkRepository.save(link);

        return recordRepository.save(record);
    }

    /**
     * 获取选片统计（后台）
     */
    public SelectionStats getStats(Long orderId) {
        List<SelectionLink> links = linkRepository.findByOrderId(orderId);
        int totalLinks = links.size();
        int completedLinks = (int) links.stream().filter(l -> "COMPLETED".equals(l.getStatus())).count();
        int totalViews = links.stream().mapToInt(SelectionLink::getViewCount).sum();

        List<SelectionRecord> records = links.stream()
                .flatMap(l -> recordRepository.findByLinkIdOrderByCreatedAtDesc(l.getId()).stream())
                .toList();
        int totalExtraCount = records.stream().mapToInt(SelectionRecord::getExtraCount).sum();
        BigDecimal totalExtraAmount = records.stream()
                .map(r -> r.getExtraAmount() != null ? r.getExtraAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new SelectionStats(totalLinks, completedLinks, totalViews,
                totalExtraCount, totalExtraAmount);
    }

    public record SelectionPageData(SelectionLink link, List<Photo> photos) {}

    public record SelectionStats(int totalLinks, int completedLinks, int totalViews,
                                  int totalExtraCount, BigDecimal totalExtraAmount) {}
}

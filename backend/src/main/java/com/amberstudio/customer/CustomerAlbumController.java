package com.amberstudio.customer;

import com.amberstudio.common.ApiResponse;
import com.amberstudio.file.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/customer/albums")
@RequiredArgsConstructor
public class CustomerAlbumController {

    private final AlbumService albumService;
    private final PhotoRepository photoRepository;
    private final FileStorageService fileStorageService;

    /**
     * 我的相册列表
     */
    @GetMapping
    public ApiResponse<List<Album>> myAlbums(
            @RequestHeader("X-Customer-Id") Long customerId) {
        return ApiResponse.ok(albumService.getCustomerAlbums(customerId));
    }

    /**
     * 相册详情
     */
    @GetMapping("/{id}")
    public ApiResponse<Album> getAlbum(
            @RequestHeader("X-Customer-Id") Long customerId,
            @PathVariable Long id) {
        Album album = albumService.getAlbum(id);
        if (!album.getCustomerId().equals(customerId)) {
            return ApiResponse.fail(403, "无权访问该相册");
        }
        return ApiResponse.ok(album);
    }

    /**
     * 相册照片列表
     */
    @GetMapping("/{id}/photos")
    public ApiResponse<List<Photo>> getPhotos(
            @RequestHeader("X-Customer-Id") Long customerId,
            @PathVariable Long id) {
        Album album = albumService.getAlbum(id);
        if (!album.getCustomerId().equals(customerId)) {
            return ApiResponse.fail(403, "无权访问该相册");
        }
        List<Photo> photos = albumService.getAlbumPhotos(id);
        photos.forEach(p -> p.setThumbnailKey(fileStorageService.getPublicUrl(p.getFileKey())));
        return ApiResponse.ok(photos);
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
    @GetMapping("/photos/{photoId}/download-url")
    public ApiResponse<Map<String, String>> getDownloadUrl(
            @RequestHeader("X-Customer-Id") Long customerId,
            @PathVariable Long photoId) {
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

        String url = fileStorageService.getPublicUrl(photo.getFileKey());
        return ApiResponse.ok(Map.of("url", url));
    }
}
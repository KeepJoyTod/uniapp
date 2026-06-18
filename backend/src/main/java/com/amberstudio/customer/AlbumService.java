package com.amberstudio.customer;

import com.amberstudio.file.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AlbumService {

    private final AlbumRepository albumRepository;
    private final PhotoRepository photoRepository;
    private final FileStorageService fileStorageService;

    /**
     * 获取客户相册列表
     */
    public List<Album> getCustomerAlbums(Long customerId) {
        return albumRepository.findByCustomerIdOrderByCreatedAtDesc(customerId);
    }

    /**
     * 获取相册详情
     */
    public Album getAlbum(Long albumId) {
        return albumRepository.findById(albumId)
                .orElseThrow(() -> new RuntimeException("相册不存在"));
    }

    /**
     * 获取相册照片列表
     */
    public List<Photo> getAlbumPhotos(Long albumId) {
        return photoRepository.findByAlbumIdAndDeletedFalseOrderBySortOrderAsc(albumId);
    }

    /**
     * 后台上传照片到相册
     */
    public List<Photo> uploadPhotos(Long albumId, List<MultipartFile> files) {
        Album album = getAlbum(albumId);
        List<Photo> uploaded = new java.util.ArrayList<>();

        for (MultipartFile file : files) {
            var result = fileStorageService.upload(file, "albums/" + albumId);

            Photo photo = Photo.builder()
                    .albumId(albumId)
                    .fileKey(result.key())
                    .originalName(result.originalName())
                    .fileSize(result.fileSize())
                    .sortOrder((int) photoRepository.countByAlbumIdAndDeletedFalse(albumId) + 1)
                    .status("UPLOADED")
                    .build();

            uploaded.add(photoRepository.save(photo));
        }

        // 更新相册总数
        album.setTotalPhotos((int) photoRepository.countByAlbumIdAndDeletedFalse(albumId));
        albumRepository.save(album);

        return uploaded;
    }

    /**
     * 客户标记照片为已选
     */
    public void selectPhoto(Long albumId, Long photoId, Long customerId) {
        Album album = getAlbum(albumId);
        if (!album.getCustomerId().equals(customerId)) {
            throw new RuntimeException("无权操作该相册");
        }

        Photo photo = photoRepository.findById(photoId)
                .orElseThrow(() -> new RuntimeException("照片不存在"));
        if (!photo.getAlbumId().equals(albumId)) {
            throw new RuntimeException("照片不属于该相册");
        }

        photo.setSelected(!photo.getSelected());
        photo.setStatus(photo.getSelected() ? "SELECTED" : "UPLOADED");
        photoRepository.save(photo);

        // 更新已选数量
        album.setSelectedCount((int) photoRepository.countByAlbumIdAndSelectedTrueAndDeletedFalse(albumId));
        albumRepository.save(album);
    }

    /**
     * 删除照片（软删除）
     */
    public void deletePhoto(Long photoId) {
        Photo photo = photoRepository.findById(photoId)
                .orElseThrow(() -> new RuntimeException("照片不存在"));
        photo.setDeleted(true);
        photoRepository.save(photo);

        // 更新相册总数
        Album album = albumRepository.findById(photo.getAlbumId()).orElse(null);
        if (album != null) {
            album.setTotalPhotos((int) photoRepository.countByAlbumIdAndDeletedFalse(album.getId()));
            albumRepository.save(album);
        }
    }
}

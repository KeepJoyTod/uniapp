package com.amberstudio.customer;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;

public interface PhotoRepository extends JpaRepository<Photo, Long> {

    List<Photo> findByAlbumIdAndDeletedFalseOrderBySortOrderAsc(Long albumId);

    long countByAlbumIdAndDeletedFalse(Long albumId);

    long countByAlbumIdAndSelectedTrueAndDeletedFalse(Long albumId);

    List<Photo> findByAlbumIdAndSelectedTrueAndDeletedFalse(Long albumId);

    @Query("select count(p) from Photo p where p.albumId in :albumIds and p.deleted = false")
    long countDownloadableByAlbumIds(Collection<Long> albumIds);
}

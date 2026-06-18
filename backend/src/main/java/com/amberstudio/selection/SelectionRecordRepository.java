package com.amberstudio.selection;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SelectionRecordRepository extends JpaRepository<SelectionRecord, Long> {

    List<SelectionRecord> findByLinkIdOrderByCreatedAtDesc(Long linkId);

    List<SelectionRecord> findByCustomerIdOrderByCreatedAtDesc(Long customerId);

    List<SelectionRecord> findByAlbumId(Long albumId);
}
package com.amberstudio.selection;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SelectionLinkRepository extends JpaRepository<SelectionLink, Long> {

    Optional<SelectionLink> findByToken(String token);

    Optional<SelectionLink> findFirstByAlbumIdAndCustomerIdOrderByCreatedAtDesc(Long albumId, Long customerId);

    List<SelectionLink> findByCustomerIdOrderByCreatedAtDesc(Long customerId);

    List<SelectionLink> findByOrderId(Long orderId);

    List<SelectionLink> findByStatus(String status);
}

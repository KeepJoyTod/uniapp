package com.amberstudio.customer;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlbumRepository extends JpaRepository<Album, Long> {

    List<Album> findByCustomerIdOrderByCreatedAtDesc(Long customerId);

    List<Album> findByCustomerId(Long customerId);

    List<Album> findByOrderId(Long orderId);

    List<Album> findByCustomerIdAndStatus(Long customerId, String status);
}

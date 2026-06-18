package com.amberstudio.customer;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    Page<Order> findByCustomerIdOrderByCreatedAtDesc(Long customerId, Pageable pageable);
    Page<Order> findByCustomerIdAndOrderStatusOrderByCreatedAtDesc(Long customerId, String orderStatus, Pageable pageable);
    Page<Order> findByOrderStatusOrderByCreatedAtDesc(String orderStatus, Pageable pageable);
    List<Order> findByCustomerIdAndOrderStatusIn(Long customerId, List<String> statuses);
    long countByCustomerId(Long customerId);
    long countByCustomerIdAndOrderStatus(Long customerId, String orderStatus);
    long countByOrderStatus(String orderStatus);
}

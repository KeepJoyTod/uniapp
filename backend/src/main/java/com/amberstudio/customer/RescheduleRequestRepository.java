package com.amberstudio.customer;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RescheduleRequestRepository extends JpaRepository<RescheduleRequest, Long> {

    List<RescheduleRequest> findByOrderIdOrderByCreatedAtDesc(Long orderId);

    List<RescheduleRequest> findByCustomerIdOrderByCreatedAtDesc(Long customerId);

    List<RescheduleRequest> findByStatus(String status);
}
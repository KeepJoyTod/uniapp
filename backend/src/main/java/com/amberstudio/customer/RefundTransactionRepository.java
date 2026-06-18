package com.amberstudio.customer;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RefundTransactionRepository extends JpaRepository<RefundTransaction, Long> {

    List<RefundTransaction> findByOrderIdOrderByCreatedAtDesc(Long orderId);

    List<RefundTransaction> findByStatus(String status);
}
package com.amberstudio.customer;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentTransactionRepository extends JpaRepository<PaymentTransaction, Long> {

    Optional<PaymentTransaction> findByTransactionNo(String transactionNo);

    Optional<PaymentTransaction> findByWechatTransactionId(String wechatTransactionId);

    List<PaymentTransaction> findByOrderId(Long orderId);

    Optional<PaymentTransaction> findFirstByOrderIdAndStatusOrderByCreatedAtDesc(Long orderId, String status);
}

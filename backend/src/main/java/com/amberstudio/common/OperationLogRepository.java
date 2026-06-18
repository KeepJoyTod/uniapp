package com.amberstudio.common;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface OperationLogRepository extends JpaRepository<OperationLog, Long> {

    List<OperationLog> findByAction(String action);

    List<OperationLog> findByTargetTypeAndTargetId(String targetType, Long targetId);

    List<OperationLog> findByOperatorIdOrderByCreatedAtDesc(Long operatorId);

    List<OperationLog> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
}
package com.customerservice.repository;

import com.customerservice.entity.APIOperationLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.List;

@Repository
public interface APIOperationLogRepository extends JpaRepository<APIOperationLog, Long> {
    List<APIOperationLog> findByOperationType(String operationType);

    @Query("SELECT SUM(al.tokensConsumed) FROM APIOperationLog al WHERE al.createdAt >= :from AND al.createdAt <= :to")
    Long getTotalTokensConsumed(LocalDateTime from, LocalDateTime to);

    @Query("SELECT SUM(al.estimatedCost) FROM APIOperationLog al WHERE al.createdAt >= :from AND al.createdAt <= :to")
    BigDecimal getTotalCostForPeriod(LocalDateTime from, LocalDateTime to);

    @Query("SELECT al FROM APIOperationLog al WHERE al.customerId = :customerId ORDER BY al.createdAt DESC")
    List<APIOperationLog> findByCustomerId(Long customerId);

    @Query("SELECT COUNT(*) FROM APIOperationLog al WHERE al.operationType = :operationType")
    long countByOperationType(String operationType);
}

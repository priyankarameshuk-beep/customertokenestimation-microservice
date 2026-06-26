package com.customerservice.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.math.BigDecimal;

@Entity
@Table(name = "api_operation_logs", indexes = {
    @Index(name = "idx_operation_type", columnList = "operationType"),
    @Index(name = "idx_created_at", columnList = "createdAt")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class APIOperationLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String operationType; // CREATE, READ, UPDATE, DELETE

    @Column(nullable = false)
    private Long customerId;

    @Column(nullable = false)
    private Integer tokensConsumed;

    @Column(nullable = false)
    private BigDecimal estimatedCost;

    @Column(nullable = false)
    private Long responseTimeMs;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private String additionalMetadata;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}

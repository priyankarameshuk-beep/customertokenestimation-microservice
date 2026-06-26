package com.customerservice.service;

import com.customerservice.dto.CostEstimationResponse;
import com.customerservice.dto.CustomerRequest;
import com.customerservice.entity.APIOperationLog;
import com.customerservice.repository.APIOperationLogRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CostEstimationService {
    private final APIOperationLogRepository operationLogRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    // Claude 3.5 Sonnet pricing (May 2024)
    // Input: $3 per 1M tokens, Output: $15 per 1M tokens
    // Average: ~$0.000009 per token (considering 1:3 input-output ratio)
    private static final BigDecimal COST_PER_MILLION_TOKENS = BigDecimal.valueOf(3.0); // Using input pricing as estimate
    private static final BigDecimal COST_PER_TOKEN = COST_PER_MILLION_TOKENS.divide(BigDecimal.valueOf(1_000_000));

    @Value("${app.cost-estimation.enable:true}")
    private boolean costEstimationEnabled;

    public void logOperation(String operationType, Long customerId, CustomerRequest request) {
        if (!costEstimationEnabled) {
            return;
        }

        try {
            long startTime = System.currentTimeMillis();
            int tokensEstimate = estimateTokensForOperation(operationType, request);
            BigDecimal estimatedCost = calculateCost(tokensEstimate);
            long responseTimeMs = System.currentTimeMillis() - startTime;

            APIOperationLog logEntry = APIOperationLog.builder()
                .operationType(operationType)
                .customerId(customerId)
                .tokensConsumed(tokensEstimate)
                .estimatedCost(estimatedCost)
                .responseTimeMs(responseTimeMs)
                .additionalMetadata(serializeRequest(request))
                .build();

            operationLogRepository.save(logEntry);
            log.info("Operation logged: type={}, tokens={}, cost=${}", operationType, tokensEstimate, estimatedCost);
        } catch (Exception e) {
            log.error("Error logging operation: ", e);
            // Don't throw exception - logging is non-critical
        }
    }

    public CostEstimationResponse estimateCostForOperation(String operationType, CustomerRequest request) {
        int tokensEstimate = estimateTokensForOperation(operationType, request);
        BigDecimal estimatedCost = calculateCost(tokensEstimate);

        return CostEstimationResponse.builder()
            .operationType(operationType)
            .tokensConsumed(tokensEstimate)
            .estimatedCostUSD(estimatedCost)
            .costPer1MTokens(COST_PER_MILLION_TOKENS)
            .details(getDetailsForOperation(operationType))
            .build();
    }

    public int estimateTokensForOperation(String operationType, CustomerRequest request) {
        // Rough token estimation based on operation type
        // Claude tokenizes at ~0.5-1 character per token average
        // Each customer record is approximately 500-800 characters

        return switch (operationType) {
            case "CREATE" -> {
                int requestTokens = request != null ? estimateTokensFromRequest(request) : 0;
                int responseTokens = 400; // Typical response size
                yield requestTokens + responseTokens + 50; // +50 for prompt overhead
            }
            case "READ" -> 300; // Simple query response
            case "UPDATE" -> {
                int requestTokens = request != null ? estimateTokensFromRequest(request) : 0;
                int responseTokens = 400;
                yield requestTokens + responseTokens + 50;
            }
            case "DELETE" -> 200;
            case "LIST" -> 600; // More tokens for list operations
            default -> 150;
        };
    }

    private int estimateTokensFromRequest(CustomerRequest request) {
        try {
            String json = objectMapper.writeValueAsString(request);
            // Rough estimate: 1 token per 4 characters for JSON
            return Math.max(100, json.length() / 4);
        } catch (Exception e) {
            log.warn("Error estimating tokens from request: ", e);
            return 100;
        }
    }

    public BigDecimal calculateCost(int tokens) {
        return BigDecimal.valueOf(tokens).multiply(COST_PER_TOKEN);
    }

    private String getDetailsForOperation(String operationType) {
        return switch (operationType) {
            case "CREATE" -> "Estimated tokens for creating new customer record with validation";
            case "READ" -> "Estimated tokens for retrieving customer record";
            case "UPDATE" -> "Estimated tokens for updating customer record with all fields";
            case "DELETE" -> "Estimated tokens for deleting customer record";
            case "LIST" -> "Estimated tokens for listing multiple customer records";
            default -> "Estimated tokens for operation";
        };
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getCostSummary() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime thirtyDaysAgo = now.minusDays(30);

        Map<String, Object> summary = new HashMap<>();
        summary.put("period", "Last 30 days");
        summary.put("totalOperations", operationLogRepository.count());
        summary.put("totalTokensConsumed", operationLogRepository.getTotalTokensConsumed(thirtyDaysAgo, now));
        summary.put("totalEstimatedCost", operationLogRepository.getTotalCostForPeriod(thirtyDaysAgo, now));

        // Operation breakdown
        Map<String, Object> operationBreakdown = new HashMap<>();
        operationBreakdown.put("CREATE", operationLogRepository.countByOperationType("CREATE"));
        operationBreakdown.put("READ", operationLogRepository.countByOperationType("READ"));
        operationBreakdown.put("UPDATE", operationLogRepository.countByOperationType("UPDATE"));
        operationBreakdown.put("DELETE", operationLogRepository.countByOperationType("DELETE"));
        summary.put("operationBreakdown", operationBreakdown);

        return summary;
    }

    private String serializeRequest(CustomerRequest request) {
        try {
            return request != null ? objectMapper.writeValueAsString(request) : null;
        } catch (Exception e) {
            log.warn("Error serializing request: ", e);
            return null;
        }
    }
}

package com.customerservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "API Operation Cost Estimation")
public class CostEstimationResponse {
    @Schema(description = "Operation type", example = "CREATE")
    private String operationType;

    @Schema(description = "Estimated tokens consumed", example = "150")
    private Integer tokensConsumed;

    @Schema(description = "Estimated cost in USD", example = "0.0025")
    private BigDecimal estimatedCostUSD;

    @Schema(description = "Cost per 1M tokens", example = "16.67")
    private BigDecimal costPer1MTokens;

    @Schema(description = "Calculation details", example = "Estimated based on customer attributes")
    private String details;
}

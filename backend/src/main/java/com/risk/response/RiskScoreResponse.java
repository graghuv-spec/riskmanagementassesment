package com.risk.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RiskScoreResponse {
    private Long riskId;
    private Long loanId;
    private BigDecimal riskScore;
    private BigDecimal probabilityDefault;
    private String riskGrade;
    private String riskLevel;
    private BigDecimal recommendedLimit;
    private String modelVersion;
    private Map<String, Object> explanation;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * Get risk level description from grade
     */
    public String getRiskLevel() {
        return switch (riskGrade) {
            case "A" -> "Low Risk";
            case "B" -> "Moderate";
            case "C" -> "High";
            case "D" -> "Very High";
            default -> "Unknown";
        };
    }
}

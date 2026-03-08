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
public class PortfolioMetricsResponse {
    private Long metricId;
    private Long institutionId;
    private BigDecimal par30;
    private BigDecimal par90;
    private BigDecimal sectorConcentration;
    private BigDecimal regionRiskIndex;
    private BigDecimal forecastDefaultRate;
    private LocalDateTime generatedAt;

    // Additional analytics
    private Map<String, Object> riskDistribution;
    private Map<String, Object> sectorExposure;
    private Integer totalActiveLoans;
    private BigDecimal totalPortfolioValue;
}

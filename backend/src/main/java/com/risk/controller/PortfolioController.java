package com.risk.controller;

import com.risk.response.ApiResponse;
import com.risk.response.PortfolioMetricsResponse;
import com.risk.service.PortfolioAnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/portfolio")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class PortfolioController {

    private final PortfolioAnalyticsService portfolioAnalyticsService;

    /**
     * Calculate and get portfolio metrics for an institution
     */
    @GetMapping("/metrics/{institutionId}")
    public ResponseEntity<ApiResponse<PortfolioMetricsResponse>> getPortfolioMetrics(
            @PathVariable Long institutionId) {
        PortfolioMetricsResponse response = portfolioAnalyticsService.getPortfolioMetricsResponse(institutionId);
        return ResponseEntity.ok(ApiResponse.success("Portfolio metrics retrieved successfully", response));
    }

    /**
     * Get latest portfolio metrics
     */
    @GetMapping("/metrics/{institutionId}/latest")
    public ResponseEntity<ApiResponse<PortfolioMetricsResponse>> getLatestMetrics(
            @PathVariable Long institutionId) {
        PortfolioMetricsResponse response = portfolioAnalyticsService.getLatestMetricsResponse(institutionId)
                .orElse(new PortfolioMetricsResponse());
        return ResponseEntity.ok(ApiResponse.success("Latest metrics retrieved successfully", response));
    }

    /**
     * Get risk distribution for an institution
     */
    @GetMapping("/risk-distribution/{institutionId}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getRiskDistribution(
            @PathVariable Long institutionId) {
        Map<String, Object> response = portfolioAnalyticsService.getPortfolioRiskDistribution(institutionId);
        return ResponseEntity.ok(ApiResponse.success("Risk distribution retrieved successfully", response));
    }

    /**
     * Get sector exposure
     */
    @GetMapping("/sector-exposure/{institutionId}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSectorExposure(
            @PathVariable Long institutionId) {
        Map<String, Object> response = portfolioAnalyticsService.getSectorExposure(institutionId);
        return ResponseEntity.ok(ApiResponse.success("Sector exposure retrieved successfully", response));
    }

    /**
     * Recalculate portfolio metrics
     */
    @PostMapping("/{institutionId}/recalculate")
    public ResponseEntity<ApiResponse<PortfolioMetricsResponse>> recalculateMetrics(
            @PathVariable Long institutionId) {
        PortfolioMetricsResponse response = portfolioAnalyticsService.calculateAndReturnMetrics(institutionId);
        return ResponseEntity.ok(ApiResponse.success("Portfolio metrics recalculated successfully", response));
    }
}

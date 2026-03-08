package com.risk.controller;

import com.risk.response.ApiResponse;
import com.risk.response.RiskScoreResponse;
import com.risk.service.RiskAssessmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/risk")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class RiskController {

    private final RiskAssessmentService riskAssessmentService;

    /**
     * Assess risk for a loan
     */
    @PostMapping("/{loanId}/assess")
    public ResponseEntity<ApiResponse<RiskScoreResponse>> assessRisk(
            @PathVariable Long loanId,
            @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        com.risk.model.RiskScore riskScore = riskAssessmentService.assessLoanRisk(loanId, userId);
        RiskScoreResponse response = mapToRiskScoreResponse(riskScore);
        return ResponseEntity.ok(ApiResponse.success("Risk assessed successfully", response));
    }

    /**
     * Get risk score for a loan
     */
    @GetMapping("/{loanId}")
    public ResponseEntity<ApiResponse<RiskScoreResponse>> getRiskScore(
            @PathVariable Long loanId) {
        com.risk.model.RiskScore riskScore = riskAssessmentService.getRiskScore(loanId);
        RiskScoreResponse response = mapToRiskScoreResponse(riskScore);
        return ResponseEntity.ok(ApiResponse.success("Risk score retrieved successfully", response));
    }

    /**
     * Get high-risk loans
     */
    @GetMapping("/high-risk/all")
    public ResponseEntity<ApiResponse<List<RiskScoreResponse>>> getHighRiskLoans() {
        List<RiskScoreResponse> response = riskAssessmentService.getHighRiskLoans()
                .stream()
                .map(this::mapToRiskScoreResponse)
                .toList();
        return ResponseEntity.ok(ApiResponse.success("High-risk loans retrieved successfully", response));
    }

    /**
     * Get high-risk loans by institution
     */
    @GetMapping("/high-risk/institution/{institutionId}")
    public ResponseEntity<ApiResponse<List<RiskScoreResponse>>> getHighRiskLoansByInstitution(
            @PathVariable Long institutionId) {
        List<RiskScoreResponse> response = riskAssessmentService.getHighRiskLoansByInstitution(institutionId)
                .stream()
                .map(this::mapToRiskScoreResponse)
                .toList();
        return ResponseEntity.ok(ApiResponse.success("High-risk loans retrieved successfully", response));
    }

    /**
     * Get risk distribution for an institution
     */
    @GetMapping("/distribution/{institutionId}")
    public ResponseEntity<ApiResponse<Map<String, Long>>> getRiskDistribution(
            @PathVariable Long institutionId) {
        Map<String, Long> response = riskAssessmentService.getRiskDistribution(institutionId);
        return ResponseEntity.ok(ApiResponse.success("Risk distribution retrieved successfully", response));
    }

    /**
     * Get risk by sector
     */
    @GetMapping("/sector/{institutionId}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getRiskBySector(
            @PathVariable Long institutionId) {
        Map<String, Object> response = riskAssessmentService.getRiskBySector(institutionId);
        return ResponseEntity.ok(ApiResponse.success("Risk by sector retrieved successfully", response));
    }

    /**
     * Helper method to map RiskScore model to RiskScoreResponse DTO
     */
    private RiskScoreResponse mapToRiskScoreResponse(com.risk.model.RiskScore riskScore) {
        Map<String, Object> explanation = null;
        try {
            if (riskScore.getExplanationJson() != null && !riskScore.getExplanationJson().isEmpty()) {
                com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                explanation = mapper.readValue(riskScore.getExplanationJson(), Map.class);
            }
        } catch (Exception e) {
            explanation = Map.of();
        }

        return RiskScoreResponse.builder()
                .riskId(riskScore.getRiskId())
                .loanId(riskScore.getLoan().getLoanId())
                .riskScore(riskScore.getRiskScore())
                .probabilityDefault(riskScore.getProbabilityDefault())
                .riskGrade(riskScore.getRiskGrade())
                .riskLevel(com.risk.model.RiskScore.getRiskLevel(riskScore.getRiskGrade()))
                .recommendedLimit(riskScore.getRecommendedLimit())
                .modelVersion(riskScore.getModelVersion())
                .explanation(explanation)
                .createdAt(riskScore.getCreatedAt())
                .updatedAt(riskScore.getUpdatedAt())
                .build();
    }
}

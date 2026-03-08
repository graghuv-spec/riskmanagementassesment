package com.risk.service;

import com.risk.ml.RiskScoringEngine;
import com.risk.model.*;
import com.risk.repository.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional
public class RiskAssessmentService {

    private final RiskScoreRepository riskScoreRepository;
    private final LoanRepository loanRepository;
    private final BorrowerRepository borrowerRepository;
    private final RepaymentRepository repaymentRepository;
    private final AuditLogRepository auditLogRepository;
    private final ObjectMapper objectMapper;

    /**
     * Assess risk for a new loan and create RiskScore
     */
    public RiskScore assessLoanRisk(Long loanId, Long userId) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new RuntimeException("Loan not found with id: " + loanId));

        Borrower borrower = loan.getBorrower();
        List<Repayment> repaymentHistory = repaymentRepository.findByLoanLoanId(loanId);

        // Calculate risk score using Phase 1 rule-based engine
        RiskScoringEngine.RiskScoreResult result = RiskScoringEngine.calculateRiskScore(borrower, loan, repaymentHistory);

        // Create and save RiskScore
        RiskScore riskScore = RiskScore.builder()
                .loan(loan)
                .riskScore(result.getRiskScore())
                .probabilityDefault(result.getProbabilityOfDefault())
                .riskGrade(result.getRiskGrade())
                .recommendedLimit(result.getRecommendedLimit())
                .modelVersion("1.0")
                .build();

        try {
            riskScore.setExplanationJson(objectMapper.writeValueAsString(result.getExplanation()));
        } catch (Exception e) {
            riskScore.setExplanationJson("{}");
        }

        RiskScore savedScore = riskScoreRepository.save(riskScore);

        // Log the risk assessment action
        if (userId != null) {
            logAuditAction(userId, "RISK_ASSESSED", "LOAN", loanId);
        }

        return savedScore;
    }

    /**
     * Get risk score for a loan
     */
    public RiskScore getRiskScore(Long loanId) {
        return riskScoreRepository.findByLoanLoanId(loanId)
                .orElseThrow(() -> new RuntimeException("Risk score not found for loan: " + loanId));
    }

    /**
     * Update risk score for existing loan (e.g., after new repayment)
     */
    public RiskScore updateRiskScore(Long loanId, Long userId) {
        RiskScore existingScore = getRiskScore(loanId);
        riskScoreRepository.delete(existingScore);

        RiskScore updated = assessLoanRisk(loanId, userId);

        // Log the update
        logAuditAction(userId, "RISK_UPDATED", "LOAN", loanId);

        return updated;
    }

    /**
     * Get all high-risk loans (Grade C and D)
     */
    public List<RiskScore> getHighRiskLoans() {
        return riskScoreRepository.findHighRiskLoans();
    }

    /**
     * Get high-risk loans by institution
     */
    public List<RiskScore> getHighRiskLoansByInstitution(Long institutionId) {
        List<RiskScore> allScores = riskScoreRepository.findRiskScoresByInstitution(institutionId);
        return allScores.stream()
                .filter(score -> "C".equals(score.getRiskGrade()) || "D".equals(score.getRiskGrade()))
                .toList();
    }

    /**
     * Get risk distribution for an institution
     */
    public Map<String, Long> getRiskDistribution(Long institutionId) {
        List<RiskScore> scores = riskScoreRepository.findRiskScoresByInstitution(institutionId);

        return Map.of(
                "A", scores.stream().filter(s -> "A".equals(s.getRiskGrade())).count(),
                "B", scores.stream().filter(s -> "B".equals(s.getRiskGrade())).count(),
                "C", scores.stream().filter(s -> "C".equals(s.getRiskGrade())).count(),
                "D", scores.stream().filter(s -> "D".equals(s.getRiskGrade())).count()
        );
    }

    /**
     * Calculate average risk score by sector
     */
    public Map<String, Object> getRiskBySector(Long institutionId) {
        List<Loan> loans = loanRepository.findByInstitutionInstitutionId(institutionId);

        return loans.stream()
                .collect(java.util.stream.Collectors.groupingBy(
                        loan -> loan.getBorrower().getBusinessSector(),
                        java.util.stream.Collectors.averagingDouble(
                                loan -> riskScoreRepository.findByLoanLoanId(loan.getLoanId())
                                        .map(rs -> rs.getRiskScore().doubleValue())
                                        .orElse(50.0)
                        )
                ));
    }

    private void logAuditAction(Long userId, String action, String entityType, Long entityId) {
        try {
            AuditLog auditLog = AuditLog.builder()
                    .user(new User() {{ setUserId(userId); }})
                    .action(action)
                    .entityType(entityType)
                    .entityId(entityId)
                    .build();
            auditLogRepository.save(auditLog);
        } catch (Exception e) {
            // Log silently to not interrupt the main operation
        }
    }
}

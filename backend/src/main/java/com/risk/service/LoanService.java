package com.risk.service;

import com.risk.model.*;
import com.risk.repository.*;
import com.risk.response.LoanResponse;
import com.risk.response.RiskScoreResponse;
import com.risk.response.RepaymentResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class LoanService {

    private final LoanRepository loanRepository;
    private final BorrowerRepository borrowerRepository;
    private final InstitutionRepository institutionRepository;
    private final RiskAssessmentService riskAssessmentService;
    private final AuditLogRepository auditLogRepository;
    private final RepaymentRepository repaymentRepository;
    private final RiskScoreRepository riskScoreRepository;
    private final ObjectMapper objectMapper;

    /**
     * Create a new loan
     */
    public Loan createLoan(Long borrowerId, Long institutionId, BigDecimal loanAmount,
                           BigDecimal interestRate, Integer tenureMonths, LocalDate disbursementDate, Long userId) {
        Borrower borrower = borrowerRepository.findById(borrowerId)
                .orElseThrow(() -> new RuntimeException("Borrower not found with id: " + borrowerId));

        Institution institution = institutionRepository.findById(institutionId)
                .orElseThrow(() -> new RuntimeException("Institution not found with id: " + institutionId));

        Loan loan = Loan.builder()
                .borrower(borrower)
                .institution(institution)
                .loanAmount(loanAmount)
                .interestRate(interestRate)
                .tenureMonths(tenureMonths)
                .disbursementDate(disbursementDate)
                .status(Loan.LoanStatus.ACTIVE)
                .build();

        Loan savedLoan = loanRepository.save(loan);

        // Automatically assess risk
        riskAssessmentService.assessLoanRisk(savedLoan.getLoanId(), userId);

        // Log the action
        logAuditAction(userId, "LOAN_CREATED", "LOAN", savedLoan.getLoanId());

        return savedLoan;
    }

    /**
     * Create loan and return LoanResponse with risk score
     */
    public LoanResponse createLoanAndAssessRisk(Long borrowerId, Long institutionId, BigDecimal loanAmount,
                                                BigDecimal interestRate, Integer tenureMonths, LocalDate disbursementDate, Long userId) {
        Loan loan = createLoan(borrowerId, institutionId, loanAmount, interestRate, tenureMonths, disbursementDate, userId);
        return getLoanWithRiskScore(loan.getLoanId());
    }

    /**
     * Get loan by ID
     */
    public Loan getLoanById(Long loanId) {
        return loanRepository.findById(loanId)
                .orElseThrow(() -> new RuntimeException("Loan not found with id: " + loanId));
    }

    /**
     * Get loan with risk score details
     */
    public LoanResponse getLoanWithRiskScore(Long loanId) {
        Loan loan = getLoanById(loanId);
        RiskScore riskScore = riskScoreRepository.findByLoanLoanId(loanId).orElse(null);
        return mapToLoanResponse(loan, riskScore);
    }

    /**
     * Get all loans for a borrower
     */
    public List<Loan> getLoansByBorrower(Long borrowerId) {
        return loanRepository.findByBorrowerBorrowerId(borrowerId);
    }

    /**
     * Get all loans for a borrower as LoanResponse
     */
    public List<LoanResponse> getLoansByBorrowerList(Long borrowerId) {
        return loanRepository.findByBorrowerBorrowerId(borrowerId)
                .stream()
                .map(loan -> {
                    RiskScore riskScore = riskScoreRepository.findByLoanLoanId(loan.getLoanId()).orElse(null);
                    return mapToLoanResponse(loan, riskScore);
                })
                .collect(Collectors.toList());
    }

    /**
     * Get all active loans for an institution
     */
    public List<Loan> getActiveLoans(Long institutionId) {
        return loanRepository.findActiveLoans(institutionId);
    }

    /**
     * Get active loans by institution as LoanResponse
     */
    public List<LoanResponse> getActiveLoansByInstitution(Long institutionId) {
        return loanRepository.findActiveLoans(institutionId)
                .stream()
                .map(loan -> {
                    RiskScore riskScore = riskScoreRepository.findByLoanLoanId(loan.getLoanId()).orElse(null);
                    return mapToLoanResponse(loan, riskScore);
                })
                .collect(Collectors.toList());
    }

    /**
     * Get all defaulted loans for an institution
     */
    public List<Loan> getDefaultedLoans(Long institutionId) {
        return loanRepository.findDefaultedLoans(institutionId);
    }

    /**
     * Get defaulted loans by institution as LoanResponse
     */
    public List<LoanResponse> getDefaultedLoansByInstitution(Long institutionId) {
        return loanRepository.findDefaultedLoans(institutionId)
                .stream()
                .map(loan -> {
                    RiskScore riskScore = riskScoreRepository.findByLoanLoanId(loan.getLoanId()).orElse(null);
                    return mapToLoanResponse(loan, riskScore);
                })
                .collect(Collectors.toList());
    }

    /**
     * Close a loan
     */
    private Loan closeLoanInternal(Long loanId, Long userId) {
        Loan loan = getLoanById(loanId);
        loan.setStatus(Loan.LoanStatus.CLOSED);
        loan.setUpdatedAt(LocalDateTime.now());

        logAuditAction(userId, "LOAN_CLOSED", "LOAN", loanId);

        return loanRepository.save(loan);
    }

    /**
     * Close loan and return LoanResponse
     */
    public LoanResponse closeLoan(Long loanId, Long userId) {
        Loan closedLoan = closeLoanInternal(loanId, userId);
        RiskScore riskScore = riskScoreRepository.findByLoanLoanId(loanId).orElse(null);
        return mapToLoanResponse(closedLoan, riskScore);
    }

    /**
     * Mark loan as defaulted (internal)
     */
    private Loan markAsDefaultedInternal(Long loanId, Long userId) {
        Loan loan = getLoanById(loanId);
        loan.setStatus(Loan.LoanStatus.DEFAULTED);
        loan.setUpdatedAt(LocalDateTime.now());

        logAuditAction(userId, "LOAN_DEFAULTED", "LOAN", loanId);

        return loanRepository.save(loan);
    }

    /**
     * Mark loan as defaulted and return LoanResponse
     */
    public LoanResponse markAsDefaulted(Long loanId, Long userId) {
        Loan defaultedLoan = markAsDefaultedInternal(loanId, userId);
        RiskScore riskScore = riskScoreRepository.findByLoanLoanId(loanId).orElse(null);
        return mapToLoanResponse(defaultedLoan, riskScore);
    }

    /**
     * Get risk score response for a loan
     */
    public RiskScoreResponse getRiskScoreResponse(Long loanId) {
        RiskScore riskScore = riskScoreRepository.findByLoanLoanId(loanId)
                .orElseThrow(() -> new RuntimeException("Risk score not found for loan: " + loanId));

        Map<String, Object> explanation = parseExplanation(riskScore.getExplanationJson());

        return RiskScoreResponse.builder()
                .riskId(riskScore.getRiskId())
                .loanId(riskScore.getLoan().getLoanId())
                .riskScore(riskScore.getRiskScore())
                .probabilityDefault(riskScore.getProbabilityDefault())
                .riskGrade(riskScore.getRiskGrade())
                .riskLevel(RiskScore.getRiskLevel(riskScore.getRiskGrade()))
                .recommendedLimit(riskScore.getRecommendedLimit())
                .modelVersion(riskScore.getModelVersion())
                .explanation(explanation)
                .createdAt(riskScore.getCreatedAt())
                .updatedAt(riskScore.getUpdatedAt())
                .build();
    }

    /**
     * Re-assess risk for a loan
     */
    public RiskScoreResponse reassessRisk(Long loanId, Long userId) {
        RiskScore updatedScore = riskAssessmentService.updateRiskScore(loanId, userId);

        Map<String, Object> explanation = parseExplanation(updatedScore.getExplanationJson());

        return RiskScoreResponse.builder()
                .riskId(updatedScore.getRiskId())
                .loanId(updatedScore.getLoan().getLoanId())
                .riskScore(updatedScore.getRiskScore())
                .probabilityDefault(updatedScore.getProbabilityDefault())
                .riskGrade(updatedScore.getRiskGrade())
                .riskLevel(RiskScore.getRiskLevel(updatedScore.getRiskGrade()))
                .recommendedLimit(updatedScore.getRecommendedLimit())
                .modelVersion(updatedScore.getModelVersion())
                .explanation(explanation)
                .createdAt(updatedScore.getCreatedAt())
                .updatedAt(updatedScore.getUpdatedAt())
                .build();
    }

    /**
     * Get loans by status
     */
    public List<Loan> getLoansByStatus(Loan.LoanStatus status) {
        return loanRepository.findByStatus(status);
    }

    /**
     * Map Loan and RiskScore to LoanResponse DTO
     */
    private LoanResponse mapToLoanResponse(Loan loan, RiskScore riskScore) {
        List<RepaymentResponse> repaymentResponses = repaymentRepository.findByLoanLoanId(loan.getLoanId())
                .stream()
                .map(r -> RepaymentResponse.builder()
                        .repaymentId(r.getRepaymentId())
                        .loanId(r.getLoan().getLoanId())
                        .dueDate(r.getDueDate())
                        .paymentDate(r.getPaymentDate())
                        .amountDue(r.getAmountDue())
                        .amountPaid(r.getAmountPaid())
                        .daysPastDue(r.getDaysPastDue())
                        .createdAt(r.getCreatedAt())
                        .status(r.getPaymentDate() != null ? "PAID" : (r.getDaysPastDue() > 0 ? "OVERDUE" : "PENDING"))
                        .build())
                .collect(Collectors.toList());

        RiskScoreResponse riskScoreResponse = null;
        if (riskScore != null) {
            Map<String, Object> explanation = parseExplanation(riskScore.getExplanationJson());

            riskScoreResponse = RiskScoreResponse.builder()
                    .riskId(riskScore.getRiskId())
                    .loanId(riskScore.getLoan().getLoanId())
                    .riskScore(riskScore.getRiskScore())
                    .probabilityDefault(riskScore.getProbabilityDefault())
                    .riskGrade(riskScore.getRiskGrade())
                    .riskLevel(RiskScore.getRiskLevel(riskScore.getRiskGrade()))
                    .recommendedLimit(riskScore.getRecommendedLimit())
                    .modelVersion(riskScore.getModelVersion())
                    .explanation(explanation)
                    .createdAt(riskScore.getCreatedAt())
                    .updatedAt(riskScore.getUpdatedAt())
                    .build();
        }

        return LoanResponse.builder()
                .loanId(loan.getLoanId())
                .borrowerId(loan.getBorrower().getBorrowerId())
                .borrowerName(loan.getBorrower().getFullName())
                .institutionId(loan.getInstitution().getInstitutionId())
                .loanAmount(loan.getLoanAmount())
                .interestRate(loan.getInterestRate())
                .tenureMonths(loan.getTenureMonths())
                .disbursementDate(loan.getDisbursementDate())
                .status(loan.getStatus().toString())
                .createdAt(loan.getCreatedAt())
                .updatedAt(loan.getUpdatedAt())
                .riskScore(riskScoreResponse)
                .repayments(repaymentResponses)
                .build();
    }

    /**
     * Parse explanation JSON
     */
    private Map<String, Object> parseExplanation(String explanationJson) {
        try {
            if (explanationJson != null && !explanationJson.isEmpty()) {
                return objectMapper.readValue(explanationJson, Map.class);
            }
        } catch (Exception e) {
            // Return empty map on parse error
        }
        return Map.of();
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
            // Log silently
        }
    }
}

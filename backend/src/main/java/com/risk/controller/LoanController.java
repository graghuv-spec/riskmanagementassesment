package com.risk.controller;

import com.risk.request.CreateLoanRequest;
import com.risk.response.ApiResponse;
import com.risk.response.LoanResponse;
import com.risk.response.RiskScoreResponse;
import com.risk.service.LoanService;
import com.risk.service.RiskAssessmentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/loans")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class LoanController {

    private final LoanService loanService;
    private final RiskAssessmentService riskAssessmentService;
    private final ObjectMapper objectMapper;

    /**
     * Create a new loan and assess its risk
     */
    @PostMapping
    public ResponseEntity<ApiResponse<LoanResponse>> createLoan(
            @RequestBody CreateLoanRequest request,
            @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        LoanResponse response = loanService.createLoanAndAssessRisk(
                request.getBorrowerId(),
                request.getInstitutionId(),
                request.getLoanAmount(),
                request.getInterestRate(),
                request.getTenureMonths(),
                request.getDisbursementDate(),
                userId
        );
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Loan created and risk assessed successfully", response));
    }

    /**
     * Get loan details with risk score
     */
    @GetMapping("/{loanId}")
    public ResponseEntity<ApiResponse<LoanResponse>> getLoanById(
            @PathVariable Long loanId) {
        LoanResponse response = loanService.getLoanWithRiskScore(loanId);
        return ResponseEntity.ok(ApiResponse.success("Loan retrieved successfully", response));
    }

    /**
     * Get all loans for a borrower
     */
    @GetMapping("/borrower/{borrowerId}")
    public ResponseEntity<ApiResponse<List<LoanResponse>>> getLoansByBorrower(
            @PathVariable Long borrowerId) {
        List<LoanResponse> response = loanService.getLoansByBorrower(borrowerId);
        return ResponseEntity.ok(ApiResponse.success("Loans retrieved successfully", response));
    }

    /**
     * Get all active loans for an institution
     */
    @GetMapping("/institution/{institutionId}/active")
    public ResponseEntity<ApiResponse<List<LoanResponse>>> getActiveLoans(
            @PathVariable Long institutionId) {
        List<LoanResponse> response = loanService.getActiveLoansByInstitution(institutionId);
        return ResponseEntity.ok(ApiResponse.success("Active loans retrieved successfully", response));
    }

    /**
     * Get all defaulted loans for an institution
     */
    @GetMapping("/institution/{institutionId}/defaulted")
    public ResponseEntity<ApiResponse<List<LoanResponse>>> getDefaultedLoans(
            @PathVariable Long institutionId) {
        List<LoanResponse> response = loanService.getDefaultedLoansByInstitution(institutionId);
        return ResponseEntity.ok(ApiResponse.success("Defaulted loans retrieved successfully", response));
    }

    /**
     * Close a loan
     */
    @PutMapping("/{loanId}/close")
    public ResponseEntity<ApiResponse<LoanResponse>> closeLoan(
            @PathVariable Long loanId,
            @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        LoanResponse response = loanService.closeLoan(loanId, userId);
        return ResponseEntity.ok(ApiResponse.success("Loan closed successfully", response));
    }

    /**
     * Mark loan as defaulted
     */
    @PutMapping("/{loanId}/default")
    public ResponseEntity<ApiResponse<LoanResponse>> markAsDefaulted(
            @PathVariable Long loanId,
            @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        LoanResponse response = loanService.markAsDefaulted(loanId, userId);
        return ResponseEntity.ok(ApiResponse.success("Loan marked as defaulted successfully", response));
    }

    /**
     * Get risk score for a loan
     */
    @GetMapping("/{loanId}/risk-score")
    public ResponseEntity<ApiResponse<RiskScoreResponse>> getRiskScore(
            @PathVariable Long loanId) {
        RiskScoreResponse response = loanService.getRiskScoreResponse(loanId);
        return ResponseEntity.ok(ApiResponse.success("Risk score retrieved successfully", response));
    }

    /**
     * Re-assess loan risk (e.g., after new repayment)
     */
    @PostMapping("/{loanId}/reassess-risk")
    public ResponseEntity<ApiResponse<RiskScoreResponse>> reassessRisk(
            @PathVariable Long loanId,
            @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        RiskScoreResponse response = loanService.reassessRisk(loanId, userId);
        return ResponseEntity.ok(ApiResponse.success("Risk score reassessed successfully", response));
    }
}

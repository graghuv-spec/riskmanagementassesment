package com.risk.service;

import com.risk.model.*;
import com.risk.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class LoanService {

    private final LoanRepository loanRepository;
    private final BorrowerRepository borrowerRepository;
    private final InstitutionRepository institutionRepository;
    private final RiskAssessmentService riskAssessmentService;
    private final AuditLogRepository auditLogRepository;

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
     * Get loan by ID
     */
    public Loan getLoanById(Long loanId) {
        return loanRepository.findById(loanId)
                .orElseThrow(() -> new RuntimeException("Loan not found with id: " + loanId));
    }

    /**
     * Get all loans for a borrower
     */
    public List<Loan> getLoansByBorrower(Long borrowerId) {
        return loanRepository.findByBorrowerBorrowerId(borrowerId);
    }

    /**
     * Get all active loans for an institution
     */
    public List<Loan> getActiveLoans(Long institutionId) {
        return loanRepository.findActiveLoans(institutionId);
    }

    /**
     * Get all defaulted loans for an institution
     */
    public List<Loan> getDefaultedLoans(Long institutionId) {
        return loanRepository.findDefaultedLoans(institutionId);
    }

    /**
     * Close a loan
     */
    public Loan closeLoan(Long loanId, Long userId) {
        Loan loan = getLoanById(loanId);
        loan.setStatus(Loan.LoanStatus.CLOSED);
        loan.setUpdatedAt(LocalDateTime.now());

        logAuditAction(userId, "LOAN_CLOSED", "LOAN", loanId);

        return loanRepository.save(loan);
    }

    /**
     * Mark loan as defaulted
     */
    public Loan markAsDefaulted(Long loanId, Long userId) {
        Loan loan = getLoanById(loanId);
        loan.setStatus(Loan.LoanStatus.DEFAULTED);
        loan.setUpdatedAt(LocalDateTime.now());

        logAuditAction(userId, "LOAN_DEFAULTED", "LOAN", loanId);

        return loanRepository.save(loan);
    }

    /**
     * Get loans by status
     */
    public List<Loan> getLoansByStatus(Loan.LoanStatus status) {
        return loanRepository.findByStatus(status);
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

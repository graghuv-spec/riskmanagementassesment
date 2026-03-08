package com.risk.repository;

import com.risk.model.Loan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LoanRepository extends JpaRepository<Loan, Long> {
    List<Loan> findByBorrowerBorrowerId(Long borrowerId);
    List<Loan> findByInstitutionInstitutionId(Long institutionId);
    List<Loan> findByStatus(Loan.LoanStatus status);

    @Query("SELECT l FROM Loan l WHERE l.institution.institutionId = :institutionId AND l.status = 'ACTIVE'")
    List<Loan> findActiveLoans(Long institutionId);

    @Query("SELECT l FROM Loan l WHERE l.institution.institutionId = :institutionId AND l.status = 'DEFAULTED'")
    List<Loan> findDefaultedLoans(Long institutionId);
}

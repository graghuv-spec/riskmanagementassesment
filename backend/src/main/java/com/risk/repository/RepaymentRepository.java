package com.risk.repository;

import com.risk.model.Repayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface RepaymentRepository extends JpaRepository<Repayment, Long> {
    List<Repayment> findByLoanLoanId(Long loanId);

    @Query("SELECT r FROM Repayment r WHERE r.loan.loanId = :loanId ORDER BY r.dueDate")
    List<Repayment> findRepaymentSchedule(Long loanId);

    @Query("SELECT r FROM Repayment r WHERE r.paymentDate IS NULL AND r.dueDate < :currentDate")
    List<Repayment> findOverdueRepayments(LocalDate currentDate);

    @Query("SELECT r FROM Repayment r WHERE r.daysPastDue > 30 AND r.paymentDate IS NULL")
    List<Repayment> findRepaymentsPastDue30();

    @Query("SELECT r FROM Repayment r WHERE r.daysPastDue > 90 AND r.paymentDate IS NULL")
    List<Repayment> findRepaymentsPastDue90();
}

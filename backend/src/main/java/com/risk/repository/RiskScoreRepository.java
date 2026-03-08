package com.risk.repository;

import com.risk.model.RiskScore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface RiskScoreRepository extends JpaRepository<RiskScore, Long> {
    Optional<RiskScore> findByLoanLoanId(Long loanId);

    List<RiskScore> findByRiskGrade(String riskGrade);

    @Query("SELECT r FROM RiskScore r WHERE r.loan.institution.institutionId = :institutionId ORDER BY r.riskScore DESC")
    List<RiskScore> findRiskScoresByInstitution(Long institutionId);

    @Query("SELECT r FROM RiskScore r WHERE r.riskScore >= :minScore ORDER BY r.riskScore DESC")
    List<RiskScore> findHighRiskScores(BigDecimal minScore);

    @Query("SELECT r FROM RiskScore r WHERE r.riskGrade IN ('C', 'D') ORDER BY r.riskScore DESC")
    List<RiskScore> findHighRiskLoans();
}

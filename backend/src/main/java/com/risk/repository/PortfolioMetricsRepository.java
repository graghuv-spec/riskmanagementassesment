package com.risk.repository;

import com.risk.model.PortfolioMetrics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PortfolioMetricsRepository extends JpaRepository<PortfolioMetrics, Long> {
    List<PortfolioMetrics> findByInstitutionInstitutionId(Long institutionId);

    Optional<PortfolioMetrics> findFirstByInstitutionInstitutionIdOrderByGeneratedAtDesc(Long institutionId);

    @Query("SELECT p FROM PortfolioMetrics p WHERE p.institution.institutionId = :institutionId ORDER BY p.generatedAt DESC LIMIT 10")
    List<PortfolioMetrics> findLatestMetrics(Long institutionId);
}

package com.risk.repository;

import com.risk.model.Risk;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RiskRepository extends JpaRepository<Risk, Long> {

    List<Risk> findByStatus(Risk.RiskStatus status);

    List<Risk> findByLevel(Risk.RiskLevel level);

    @Query("SELECT r FROM Risk r WHERE r.probability * r.impact >= :minScore ORDER BY r.riskScore DESC")
    List<Risk> findHighRiskItems(Integer minScore);
}

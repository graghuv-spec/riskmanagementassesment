package com.risk.repository;

import com.risk.model.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    List<AuditLog> findByUserUserId(Long userId);
    List<AuditLog> findByEntityType(String entityType);

    @Query("SELECT a FROM AuditLog a WHERE a.timestamp >= :startTime AND a.timestamp <= :endTime ORDER BY a.timestamp DESC")
    List<AuditLog> findAuditLogsBetweenDates(LocalDateTime startTime, LocalDateTime endTime);

    @Query("SELECT a FROM AuditLog a WHERE a.user.institution.institutionId = :institutionId ORDER BY a.timestamp DESC")
    List<AuditLog> findAuditLogsByInstitution(Long institutionId);
}

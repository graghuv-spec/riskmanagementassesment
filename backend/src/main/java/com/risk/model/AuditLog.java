package com.risk.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "audit_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long logId;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @Column(nullable = false)
    private String action;

    @Column(name = "entity_type")
    private String entityType;

    @Column(name = "entity_id")
    private Long entityId;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    @Column(name = "ip_address")
    private String ipAddress;

    @PrePersist
    protected void onCreate() {
        timestamp = LocalDateTime.now();
    }

    public static AuditLog.AuditLogBuilder builder() {
        return new AuditLog.AuditLogBuilder();
    }

    public static class AuditLogBuilder {
        private Long logId;
        private User user;
        private String action;
        private String entityType;
        private Long entityId;
        private LocalDateTime timestamp;
        private String ipAddress;

        public AuditLogBuilder logId(Long logId) {
            this.logId = logId;
            return this;
        }

        public AuditLogBuilder user(User user) {
            this.user = user;
            return this;
        }

        public AuditLogBuilder action(String action) {
            this.action = action;
            return this;
        }

        public AuditLogBuilder entityType(String entityType) {
            this.entityType = entityType;
            return this;
        }

        public AuditLogBuilder entityId(Long entityId) {
            this.entityId = entityId;
            return this;
        }

        public AuditLogBuilder timestamp(LocalDateTime timestamp) {
            this.timestamp = timestamp;
            return this;
        }

        public AuditLogBuilder ipAddress(String ipAddress) {
            this.ipAddress = ipAddress;
            return this;
        }

        public AuditLog build() {
            AuditLog auditLog = new AuditLog();
            auditLog.logId = this.logId;
            auditLog.user = this.user;
            auditLog.action = this.action;
            auditLog.entityType = this.entityType;
            auditLog.entityId = this.entityId;
            auditLog.timestamp = this.timestamp != null ? this.timestamp : LocalDateTime.now();
            auditLog.ipAddress = this.ipAddress;
            return auditLog;
        }
    }
}

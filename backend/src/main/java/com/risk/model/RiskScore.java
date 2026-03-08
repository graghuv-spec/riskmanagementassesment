package com.risk.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "risk_scores")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RiskScore {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long riskId;

    @OneToOne
    @JoinColumn(name = "loan_id", nullable = false, unique = true)
    private Loan loan;

    @Column(name = "risk_score")
    private BigDecimal riskScore;

    @Column(name = "probability_default")
    private BigDecimal probabilityDefault;

    @Column(name = "risk_grade")
    private String riskGrade;

    @Column(name = "recommended_limit")
    private BigDecimal recommendedLimit;

    @Column(name = "model_version")
    private String modelVersion = "1.0";

    @Column(name = "explanation_json", columnDefinition = "TEXT")
    private String explanationJson;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public static String calculateRiskGrade(BigDecimal score) {
        if (score.compareTo(new BigDecimal("80")) >= 0) {
            return "A";
        } else if (score.compareTo(new BigDecimal("60")) >= 0) {
            return "B";
        } else if (score.compareTo(new BigDecimal("40")) >= 0) {
            return "C";
        } else {
            return "D";
        }
    }

    public static String getRiskLevel(String grade) {
        return switch (grade) {
            case "A" -> "Low Risk";
            case "B" -> "Moderate";
            case "C" -> "High";
            case "D" -> "Very High";
            default -> "Unknown";
        };
    }
}

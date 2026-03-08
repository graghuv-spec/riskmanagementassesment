package com.risk.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "portfolio_metrics")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PortfolioMetrics {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long metricId;

    @ManyToOne
    @JoinColumn(name = "institution_id", nullable = false)
    private Institution institution;

    @Column(name = "par_30")
    private BigDecimal par30;

    @Column(name = "par_90")
    private BigDecimal par90;

    @Column(name = "sector_concentration")
    private BigDecimal sectorConcentration;

    @Column(name = "region_risk_index")
    private BigDecimal regionRiskIndex;

    @Column(name = "forecast_default_rate")
    private BigDecimal forecastDefaultRate;

    @Column(name = "generated_at")
    private LocalDateTime generatedAt;

    @PrePersist
    protected void onCreate() {
        generatedAt = LocalDateTime.now();
    }
}

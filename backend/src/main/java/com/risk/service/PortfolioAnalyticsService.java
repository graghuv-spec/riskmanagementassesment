package com.risk.service;

import com.risk.model.*;
import com.risk.repository.*;
import com.risk.response.PortfolioMetricsResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class PortfolioAnalyticsService {

    private final PortfolioMetricsRepository portfolioMetricsRepository;
    private final LoanRepository loanRepository;
    private final RepaymentRepository repaymentRepository;
    private final RiskScoreRepository riskScoreRepository;
    private final BorrowerRepository borrowerRepository;
    private final AuditLogRepository auditLogRepository;

    /**
     * Calculate and save portfolio metrics for an institution
     */
    public PortfolioMetrics calculatePortfolioMetrics(Long institutionId) {
        List<Loan> activeLoans = loanRepository.findActiveLoans(institutionId);
        List<Loan> defaultedLoans = loanRepository.findDefaultedLoans(institutionId);

        // Calculate PAR 30 and PAR 90
        BigDecimal par30 = calculatePAR(activeLoans, 30);
        BigDecimal par90 = calculatePAR(activeLoans, 90);

        // Calculate sector concentration
        BigDecimal sectorConcentration = calculateSectorConcentration(activeLoans);

        // Calculate region risk index
        BigDecimal regionRiskIndex = calculateRegionRiskIndex(activeLoans);

        // Forecast default rate
        BigDecimal forecastDefaultRate = calculateForecastDefaultRate(activeLoans, defaultedLoans);

        Institution institution = new Institution();
        institution.setInstitutionId(institutionId);

        PortfolioMetrics metrics = PortfolioMetrics.builder()
                .institution(institution)
                .par30(par30)
                .par90(par90)
                .sectorConcentration(sectorConcentration)
                .regionRiskIndex(regionRiskIndex)
                .forecastDefaultRate(forecastDefaultRate)
                .build();

        return portfolioMetricsRepository.save(metrics);
    }

    /**
     * Get latest portfolio metrics for an institution
     */
    public Optional<PortfolioMetrics> getLatestMetrics(Long institutionId) {
        return portfolioMetricsRepository.findFirstByInstitutionInstitutionIdOrderByGeneratedAtDesc(institutionId);
    }

    /**
     * Get portfolio metrics history for trend analysis
     */
    public List<PortfolioMetrics> getMetricsHistory(Long institutionId) {
        return portfolioMetricsRepository.findLatestMetrics(institutionId);
    }

    /**
     * Calculate Portfolio At Risk (PAR) for given days past due threshold
     * PAR = (Sum of loans with days past due >= X) / (Total outstanding portfolio)
     */
    private BigDecimal calculatePAR(List<Loan> loans, int daysPastDue) {
        BigDecimal totalOutstanding = loans.stream()
                .map(Loan::getLoanAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (totalOutstanding.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal parAmount = loans.stream()
                .flatMap(loan -> repaymentRepository.findByLoanLoanId(loan.getLoanId()).stream())
                .filter(r -> r.getDaysPastDue() >= daysPastDue && r.getPaymentDate() == null)
                .map(Repayment::getAmountDue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return parAmount.divide(totalOutstanding, 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"))
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calculate sector concentration risk
     * Percentage of portfolio in largest sector
     */
    private BigDecimal calculateSectorConcentration(List<Loan> loans) {
        if (loans.isEmpty()) {
            return BigDecimal.ZERO;
        }

        BigDecimal totalAmount = loans.stream()
                .map(Loan::getLoanAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal maxSectorAmount = loans.stream()
                .collect(Collectors.groupingBy(
                        loan -> loan.getBorrower().getBusinessSector(),
                        Collectors.reducing(BigDecimal.ZERO, Loan::getLoanAmount, BigDecimal::add)
                ))
                .values()
                .stream()
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);

        return maxSectorAmount.divide(totalAmount, 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"))
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calculate region risk index based on loan distribution by location
     */
    private BigDecimal calculateRegionRiskIndex(List<Loan> loans) {
        if (loans.isEmpty()) {
            return new BigDecimal("50");
        }

        // Get average high-risk percentage by region
        Map<String, List<Loan>> loansByLocation = loans.stream()
                .collect(Collectors.groupingBy(loan -> loan.getBorrower().getLocation()));

        BigDecimal avgHighRiskPercentage = new BigDecimal(
                loansByLocation.values().stream()
                        .mapToDouble(regionLoans -> {
                            long highRiskCount = regionLoans.stream()
                                    .flatMap(loan -> riskScoreRepository.findByLoanLoanId(loan.getLoanId()).stream())
                                    .filter(rs -> "C".equals(rs.getRiskGrade()) || "D".equals(rs.getRiskGrade()))
                                    .count();
                            return (double) highRiskCount / regionLoans.size();
                        })
                        .average()
                        .orElse(0.0) * 100
        );

        return avgHighRiskPercentage.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Forecast default rate based on current high-risk loans
     */
    private BigDecimal calculateForecastDefaultRate(List<Loan> activeLoans, List<Loan> defaultedLoans) {
        if (activeLoans.isEmpty()) {
            return BigDecimal.ZERO;
        }

        // Count high-risk loans (C and D grades)
        long highRiskCount = activeLoans.stream()
                .flatMap(loan -> riskScoreRepository.findByLoanLoanId(loan.getLoanId()).stream())
                .filter(rs -> "C".equals(rs.getRiskGrade()) || "D".equals(rs.getRiskGrade()))
                .count();

        // Project default rate based on high-risk loans
        // Assumption: C grade has 10% default rate, D grade has 30% default rate
        BigDecimal projectedDefaults = activeLoans.stream()
                .flatMap(loan -> riskScoreRepository.findByLoanLoanId(loan.getLoanId()).stream())
                .map(rs -> {
                    if ("C".equals(rs.getRiskGrade())) {
                        return rs.getLoan().getLoanAmount().multiply(new BigDecimal("0.10"));
                    } else if ("D".equals(rs.getRiskGrade())) {
                        return rs.getLoan().getLoanAmount().multiply(new BigDecimal("0.30"));
                    }
                    return BigDecimal.ZERO;
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalActiveAmount = activeLoans.stream()
                .map(Loan::getLoanAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (totalActiveAmount.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }

        return projectedDefaults.divide(totalActiveAmount, 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"))
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Get risk distribution in portfolio
     */
    public Map<String, Object> getPortfolioRiskDistribution(Long institutionId) {
        List<Loan> loans = loanRepository.findByInstitutionInstitutionId(institutionId);

        Map<String, Long> gradeDistribution = new HashMap<>();
        gradeDistribution.put("A", 0L);
        gradeDistribution.put("B", 0L);
        gradeDistribution.put("C", 0L);
        gradeDistribution.put("D", 0L);

        loans.forEach(loan -> {
            riskScoreRepository.findByLoanLoanId(loan.getLoanId()).ifPresent(rs -> {
                gradeDistribution.merge(rs.getRiskGrade(), 1L, Long::sum);
            });
        });

        return Map.of(
                "distribution", gradeDistribution,
                "total", loans.size()
        );
    }

    /**
     * Get sector exposure
     */
    public Map<String, Object> getSectorExposure(Long institutionId) {
        List<Loan> loans = loanRepository.findByInstitutionInstitutionId(institutionId);
        BigDecimal totalAmount = loans.stream()
                .map(Loan::getLoanAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (totalAmount.compareTo(BigDecimal.ZERO) == 0) {
            return Collections.emptyMap();
        }

        final BigDecimal finalTotal = totalAmount;
        return loans.stream()
                .collect(Collectors.groupingBy(
                        loan -> loan.getBorrower().getBusinessSector(),
                        Collectors.reducing(BigDecimal.ZERO, Loan::getLoanAmount, BigDecimal::add)
                ))
                .entrySet()
                .stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> Map.of(
                                "amount", entry.getValue(),
                                "percentage", entry.getValue().divide(finalTotal, 4, RoundingMode.HALF_UP)
                                        .multiply(new BigDecimal("100"))
                                        .setScale(2, RoundingMode.HALF_UP)
                        )
                ));
    }

    /**
     * Get portfolio metrics as response DTO
     */
    public PortfolioMetricsResponse getPortfolioMetricsResponse(Long institutionId) {
        PortfolioMetrics metrics = calculatePortfolioMetrics(institutionId);
        return mapToPortfolioMetricsResponse(metrics, institutionId);
    }

    /**
     * Get latest portfolio metrics as response DTO
     */
    public Optional<PortfolioMetricsResponse> getLatestMetricsResponse(Long institutionId) {
        return portfolioMetricsRepository.findFirstByInstitutionInstitutionIdOrderByGeneratedAtDesc(institutionId)
                .map(metrics -> mapToPortfolioMetricsResponse(metrics, institutionId));
    }

    /**
     * Calculate and return portfolio metrics as response DTO
     */
    public PortfolioMetricsResponse calculateAndReturnMetrics(Long institutionId) {
        PortfolioMetrics metrics = calculatePortfolioMetrics(institutionId);
        return mapToPortfolioMetricsResponse(metrics, institutionId);
    }

    /**
     * Map PortfolioMetrics to PortfolioMetricsResponse DTO
     */
    private PortfolioMetricsResponse mapToPortfolioMetricsResponse(PortfolioMetrics metrics, Long institutionId) {
        List<Loan> loans = loanRepository.findByInstitutionInstitutionId(institutionId);
        BigDecimal totalPortfolioValue = loans.stream()
                .filter(l -> "ACTIVE".equals(l.getStatus().toString()))
                .map(Loan::getLoanAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return PortfolioMetricsResponse.builder()
                .metricId(metrics.getMetricId())
                .institutionId(metrics.getInstitution().getInstitutionId())
                .par30(metrics.getPar30())
                .par90(metrics.getPar90())
                .sectorConcentration(metrics.getSectorConcentration())
                .regionRiskIndex(metrics.getRegionRiskIndex())
                .forecastDefaultRate(metrics.getForecastDefaultRate())
                .generatedAt(metrics.getGeneratedAt())
                .riskDistribution(getPortfolioRiskDistribution(institutionId))
                .sectorExposure(getSectorExposure(institutionId))
                .totalActiveLoans((int) loans.stream()
                        .filter(l -> "ACTIVE".equals(l.getStatus().toString()))
                        .count())
                .totalPortfolioValue(totalPortfolioValue)
                .build();
    }
}

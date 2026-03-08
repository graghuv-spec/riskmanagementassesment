package com.risk.ml;

import com.risk.model.Borrower;
import com.risk.model.Loan;
import com.risk.model.Repayment;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Phase 1: Rule-Based Risk Scoring Model
 *
 * Risk Score Calculation:
 * Risk Score = (Income Stability Weight × Income Score) +
 *              (Repayment History Weight × Repayment Score) +
 *              (Collateral Ratio Weight × Collateral Score) +
 *              (Sector Risk Weight × Sector Risk Score) +
 *              (Location Risk Weight × Regional Score)
 *
 * Scaled to 0-100
 */
public class RiskScoringEngine {

    // Weights for different risk factors (sum = 1.0)
    private static final BigDecimal INCOME_WEIGHT = new BigDecimal("0.25");
    private static final BigDecimal REPAYMENT_WEIGHT = new BigDecimal("0.35");
    private static final BigDecimal COLLATERAL_WEIGHT = new BigDecimal("0.15");
    private static final BigDecimal SECTOR_WEIGHT = new BigDecimal("0.15");
    private static final BigDecimal LOCATION_WEIGHT = new BigDecimal("0.10");

    @Data
    @NoArgsConstructor
    public static class RiskScoreResult {
        private BigDecimal riskScore;
        private BigDecimal probabilityOfDefault;
        private String riskGrade;
        private BigDecimal recommendedLimit;
        private Map<String, Object> explanation;

        public RiskScoreResult(BigDecimal riskScore, BigDecimal probabilityOfDefault,
                               String riskGrade, BigDecimal recommendedLimit,
                               Map<String, Object> explanation) {
            this.riskScore = riskScore;
            this.probabilityOfDefault = probabilityOfDefault;
            this.riskGrade = riskGrade;
            this.recommendedLimit = recommendedLimit;
            this.explanation = explanation;
        }
    }

    /**
     * Calculate risk score for a loan based on borrower and loan details
     */
    public static RiskScoreResult calculateRiskScore(Borrower borrower, Loan loan, List<Repayment> repaymentHistory) {
        Map<String, Object> explanation = new HashMap<>();

        // Calculate individual scores
        BigDecimal incomeScore = calculateIncomeScore(borrower, loan);
        explanation.put("incomeScore", incomeScore);

        BigDecimal repaymentScore = calculateRepaymentScore(repaymentHistory, borrower);
        explanation.put("repaymentScore", repaymentScore);

        BigDecimal collateralScore = calculateCollateralScore(borrower, loan);
        explanation.put("collateralScore", collateralScore);

        BigDecimal sectorScore = calculateSectorScore(borrower.getBusinessSector());
        explanation.put("sectorScore", sectorScore);

        BigDecimal locationScore = calculateLocationScore(borrower.getLocation());
        explanation.put("locationScore", locationScore);

        // Calculate weighted risk score
        BigDecimal riskScore = INCOME_WEIGHT.multiply(incomeScore)
                .add(REPAYMENT_WEIGHT.multiply(repaymentScore))
                .add(COLLATERAL_WEIGHT.multiply(collateralScore))
                .add(SECTOR_WEIGHT.multiply(sectorScore))
                .add(LOCATION_WEIGHT.multiply(locationScore));

        riskScore = riskScore.setScale(2, RoundingMode.HALF_UP);

        // Probability of Default (inverse of risk score: higher score = lower default probability)
        BigDecimal probabilityOfDefault = new BigDecimal("100").subtract(riskScore)
                .divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP);

        // Risk Grade
        String riskGrade = calculateRiskGrade(riskScore);

        // Recommended Loan Limit
        BigDecimal recommendedLimit = calculateRecommendedLimit(borrower, riskScore);

        explanation.put("weights", Map.of(
                "income", INCOME_WEIGHT,
                "repayment", REPAYMENT_WEIGHT,
                "collateral", COLLATERAL_WEIGHT,
                "sector", SECTOR_WEIGHT,
                "location", LOCATION_WEIGHT
        ));
        explanation.put("riskFactors", Map.of(
                "businessSector", borrower.getBusinessSector(),
                "location", borrower.getLocation(),
                "loanAmount", loan.getLoanAmount(),
                "collateralRatio", calculateCollateralRatio(borrower, loan)
        ));

        return new RiskScoreResult(riskScore, probabilityOfDefault, riskGrade, recommendedLimit, explanation);
    }

    /**
     * Calculate income stability score (0-100)
     * Higher income and lower debt-to-income ratio = better score
     */
    private static BigDecimal calculateIncomeScore(Borrower borrower, Loan loan) {
        if (borrower.getMonthlyIncome() == null || borrower.getMonthlyIncome().compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal monthlyPayment = calculateMonthlyPayment(loan);
        BigDecimal debtToIncomeRatio = monthlyPayment.divide(borrower.getMonthlyIncome(), 4, RoundingMode.HALF_UP);

        // Score: 100 if DTI < 0.3, decreases as DTI increases
        BigDecimal score = new BigDecimal("100")
                .subtract(debtToIncomeRatio.multiply(new BigDecimal("150")));

        return score.max(BigDecimal.ZERO).min(new BigDecimal("100"));
    }

    /**
     * Calculate repayment history score (0-100)
     * Based on payment timeliness and history
     */
    private static BigDecimal calculateRepaymentScore(List<Repayment> repaymentHistory, Borrower borrower) {
        // New borrower without history: 60 (neutral)
        if (repaymentHistory == null || repaymentHistory.isEmpty()) {
            return new BigDecimal("60");
        }

        // Count on-time, late, and overdue payments
        int totalPayments = repaymentHistory.size();
        long onTimePayments = repaymentHistory.stream()
                .filter(r -> r.getPaymentDate() != null && r.getPaymentDate().compareTo(r.getDueDate()) <= 0)
                .count();

        long pastDue30 = repaymentHistory.stream()
                .filter(r -> r.getDaysPastDue() > 30 && r.getDaysPastDue() <= 90)
                .count();

        long pastDue90Plus = repaymentHistory.stream()
                .filter(r -> r.getDaysPastDue() > 90)
                .count();

        // Calculate score
        BigDecimal onTimePercentage = new BigDecimal(onTimePayments)
                .divide(new BigDecimal(totalPayments), 2, RoundingMode.HALF_UP);

        BigDecimal score = onTimePercentage.multiply(new BigDecimal("100"));
        score = score.subtract(new BigDecimal(pastDue30).multiply(new BigDecimal("5")));
        score = score.subtract(new BigDecimal(pastDue90Plus).multiply(new BigDecimal("15")));

        return score.max(BigDecimal.ZERO).min(new BigDecimal("100"));
    }

    /**
     * Calculate collateral score (0-100)
     * Based on collateral-to-loan ratio
     */
    private static BigDecimal calculateCollateralScore(Borrower borrower, Loan loan) {
        if (borrower.getCollateralValue() == null || borrower.getCollateralValue().compareTo(BigDecimal.ZERO) <= 0) {
            return new BigDecimal("30"); // Low score if no collateral
        }

        BigDecimal collateralRatio = calculateCollateralRatio(borrower, loan);

        // Score: 100 if ratio >= 1.5, decreases as ratio decreases
        BigDecimal score = collateralRatio.multiply(new BigDecimal("66.67"));

        return score.max(BigDecimal.ZERO).min(new BigDecimal("100"));
    }

    /**
     * Calculate sector risk score (0-100)
     * Lower score = higher risk
     */
    private static BigDecimal calculateSectorScore(String businessSector) {
        if (businessSector == null) {
            return new BigDecimal("50"); // Neutral for unknown
        }

        return switch (businessSector.toLowerCase()) {
            case "agriculture" -> new BigDecimal("45");
            case "retail" -> new BigDecimal("55");
            case "manufacturing" -> new BigDecimal("65");
            case "healthcare" -> new BigDecimal("75");
            case "technology" -> new BigDecimal("80");
            case "finance" -> new BigDecimal("70");
            case "education" -> new BigDecimal("72");
            case "real_estate" -> new BigDecimal("60");
            case "hospitality" -> new BigDecimal("50");
            case "construction" -> new BigDecimal("48");
            default -> new BigDecimal("50");
        };
    }

    /**
     * Calculate location risk score (0-100)
     * Based on region stability and economic indicators
     */
    private static BigDecimal calculateLocationScore(String location) {
        if (location == null) {
            return new BigDecimal("50"); // Neutral for unknown
        }

        // Simplified regional risk scoring - can be enhanced with actual data
        return switch (location.toLowerCase()) {
            case "urban" -> new BigDecimal("75");
            case "semi-urban" -> new BigDecimal("65");
            case "rural" -> new BigDecimal("45");
            case "developed" -> new BigDecimal("80");
            case "developing" -> new BigDecimal("50");
            default -> new BigDecimal("60");
        };
    }

    /**
     * Calculate monthly payment for the loan
     */
    private static BigDecimal calculateMonthlyPayment(Loan loan) {
        BigDecimal monthlyRate = loan.getInterestRate()
                .divide(new BigDecimal("100").multiply(new BigDecimal("12")), 6, RoundingMode.HALF_UP);

        BigDecimal numerator = loan.getLoanAmount().multiply(monthlyRate)
                .multiply(new BigDecimal(Math.pow(1 + monthlyRate.doubleValue(), loan.getTenureMonths())));

        BigDecimal denominator = new BigDecimal(Math.pow(1 + monthlyRate.doubleValue(), loan.getTenureMonths()) - 1);

        return numerator.divide(denominator, 2, RoundingMode.HALF_UP);
    }

    /**
     * Calculate collateral-to-loan ratio
     */
    private static BigDecimal calculateCollateralRatio(Borrower borrower, Loan loan) {
        if (borrower.getCollateralValue() == null || loan.getLoanAmount() == null) {
            return BigDecimal.ZERO;
        }
        return borrower.getCollateralValue().divide(loan.getLoanAmount(), 2, RoundingMode.HALF_UP);
    }

    /**
     * Calculate risk grade based on score
     */
    private static String calculateRiskGrade(BigDecimal score) {
        if (score.compareTo(new BigDecimal("80")) >= 0) {
            return "A"; // Low Risk
        } else if (score.compareTo(new BigDecimal("60")) >= 0) {
            return "B"; // Moderate
        } else if (score.compareTo(new BigDecimal("40")) >= 0) {
            return "C"; // High
        } else {
            return "D"; // Very High
        }
    }

    /**
     * Calculate recommended loan limit based on borrower and risk score
     */
    private static BigDecimal calculateRecommendedLimit(Borrower borrower, BigDecimal riskScore) {
        if (borrower.getMonthlyIncome() == null) {
            return BigDecimal.ZERO;
        }

        // Base limit: 3-6x monthly income based on risk grade
        BigDecimal multiplier = switch (calculateRiskGrade(riskScore)) {
            case "A" -> new BigDecimal("6");
            case "B" -> new BigDecimal("4");
            case "C" -> new BigDecimal("2");
            case "D" -> new BigDecimal("0.5");
            default -> new BigDecimal("3");
        };

        return borrower.getMonthlyIncome().multiply(multiplier).setScale(2, RoundingMode.HALF_UP);
    }
}

package com.risk.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LoanResponse {
    private Long loanId;
    private Long borrowerId;
    private String borrowerName;
    private Long institutionId;
    private BigDecimal loanAmount;
    private BigDecimal interestRate;
    private Integer tenureMonths;
    private LocalDate disbursementDate;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private RiskScoreResponse riskScore;
    private List<RepaymentResponse> repayments;
}

package com.risk.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BorrowerResponse {
    private Long borrowerId;
    private Long institutionId;
    private String fullName;
    private String nationalId;
    private String gender;
    private Integer age;
    private String location;
    private String businessSector;
    private BigDecimal monthlyIncome;
    private BigDecimal collateralValue;
    private Integer activeLoansCount;
    private BigDecimal totalOutstandingBalance;
    private LocalDateTime createdAt;
}

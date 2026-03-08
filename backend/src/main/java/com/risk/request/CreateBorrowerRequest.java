package com.risk.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateBorrowerRequest {
    private Long institutionId;
    private String fullName;
    private String nationalId;
    private String gender;
    private Integer age;
    private String location;
    private String businessSector;
    private BigDecimal monthlyIncome;
    private BigDecimal collateralValue;
}

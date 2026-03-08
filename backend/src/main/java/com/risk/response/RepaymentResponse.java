package com.risk.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RepaymentResponse {
    private Long repaymentId;
    private Long loanId;
    private LocalDate dueDate;
    private LocalDate paymentDate;
    private BigDecimal amountDue;
    private BigDecimal amountPaid;
    private Integer daysPastDue;
    private LocalDateTime createdAt;
    private String status;
}

package com.risk.controller;

import com.risk.BaseIntegrationTest;
import com.risk.request.CreateLoanRequest;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class LoanControllerIntegrationTest extends BaseIntegrationTest {

    private static final String BASE_URL = "/api/loans";

    @Test
    void testCreateLoan_Success() throws Exception {
        CreateLoanRequest request = CreateLoanRequest.builder()
                .borrowerId(testData.borrowers.get(0).getBorrowerId())
                .institutionId(testData.institution.getInstitutionId())
                .loanAmount(new BigDecimal("20000.00"))
                .interestRate(new BigDecimal("10.5"))
                .tenureMonths(36)
                .disbursementDate(LocalDate.now())
                .build();

        mockMvc.perform(post(BASE_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(asJsonString(request))
                .header("X-User-Id", testData.user.getUserId()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.loanAmount").value(20000.00))
                .andExpect(jsonPath("$.data.status").value("ACTIVE"))
                .andExpect(jsonPath("$.data.riskScore").exists())
                .andExpect(jsonPath("$.data.riskScore.riskGrade").exists());
    }

    @Test
    void testGetLoanById_WithRiskScore() throws Exception {
        Long loanId = testData.loans.get(0).getLoanId();

        mockMvc.perform(get(BASE_URL + "/" + loanId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.loanId").value(loanId))
                .andExpect(jsonPath("$.data.loanAmount").value(10000.00))
                .andExpect(jsonPath("$.data.status").value("ACTIVE"))
                .andExpect(jsonPath("$.data.riskScore").exists());
    }

    @Test
    void testGetLoanById_NotFound() throws Exception {
        mockMvc.perform(get(BASE_URL + "/99999")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void testGetLoansByBorrower_Success() throws Exception {
        Long borrowerId = testData.borrowers.get(0).getBorrowerId();

        mockMvc.perform(get(BASE_URL + "/borrower/" + borrowerId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data", hasSize(2))) // 2 loans for this borrower
                .andExpect(jsonPath("$.data[0].borrowerName").value("John Doe"));
    }

    @Test
    void testGetActiveLoans_Success() throws Exception {
        Long institutionId = testData.institution.getInstitutionId();

        mockMvc.perform(get(BASE_URL + "/institution/" + institutionId + "/active")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data", hasSize(greaterThan(0))))
                .andExpect(jsonPath("$.data[*].status", everyItem(equalTo("ACTIVE"))));
    }

    @Test
    void testGetDefaultedLoans_Success() throws Exception {
        Long institutionId = testData.institution.getInstitutionId();

        mockMvc.perform(get(BASE_URL + "/institution/" + institutionId + "/defaulted")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].status").value("DEFAULTED"));
    }

    @Test
    void testCloseLoan_Success() throws Exception {
        Long loanId = testData.loans.get(0).getLoanId();

        mockMvc.perform(put(BASE_URL + "/" + loanId + "/close")
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-User-Id", testData.user.getUserId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("CLOSED"));

        // Verify status changed
        mockMvc.perform(get(BASE_URL + "/" + loanId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("CLOSED"));
    }

    @Test
    void testMarkAsDefaulted_Success() throws Exception {
        Long loanId = testData.loans.get(0).getLoanId();

        mockMvc.perform(put(BASE_URL + "/" + loanId + "/default")
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-User-Id", testData.user.getUserId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("DEFAULTED"));
    }

    @Test
    void testGetRiskScore_Success() throws Exception {
        Long loanId = testData.loans.get(0).getLoanId();

        mockMvc.perform(get(BASE_URL + "/" + loanId + "/risk-score")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.riskGrade").value(anyOf(equalTo("A"), equalTo("B"), equalTo("C"), equalTo("D"))))
                .andExpect(jsonPath("$.data.riskScore").exists())
                .andExpect(jsonPath("$.data.probabilityDefault").exists())
                .andExpect(jsonPath("$.data.recommendedLimit").exists());
    }

    @Test
    void testReassessRisk_Success() throws Exception {
        Long loanId = testData.loans.get(0).getLoanId();

        mockMvc.perform(post(BASE_URL + "/" + loanId + "/reassess-risk")
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-User-Id", testData.user.getUserId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.riskGrade").exists())
                .andExpect(jsonPath("$.data.riskScore").exists());
    }

    @Test
    void testLoanResponse_IncludesRepaymentSchedule() throws Exception {
        Long loanId = testData.loans.get(0).getLoanId();

        mockMvc.perform(get(BASE_URL + "/" + loanId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.repayments").isArray())
                .andExpect(jsonPath("$.data.repayments", hasSize(greaterThanOrEqualTo(0))));
    }
}

package com.risk.controller;

import com.risk.BaseIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class RiskControllerIntegrationTest extends BaseIntegrationTest {

    private static final String BASE_URL = "/api/risk";

    @Test
    void testAssessRisk_Success() throws Exception {
        Long loanId = testData.loans.get(0).getLoanId();

        mockMvc.perform(post(BASE_URL + "/" + loanId + "/assess")
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-User-Id", testData.user.getUserId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.riskGrade").value(anyOf(equalTo("A"), equalTo("B"), equalTo("C"), equalTo("D"))))
                .andExpect(jsonPath("$.data.riskScore").exists())
                .andExpect(jsonPath("$.data.probabilityDefault").exists())
                .andExpect(jsonPath("$.data.recommendedLimit").exists())
                .andExpect(jsonPath("$.data.explanation").exists());
    }

    @Test
    void testGetRiskScore_Success() throws Exception {
        Long loanId = testData.loans.get(0).getLoanId();

        mockMvc.perform(get(BASE_URL + "/" + loanId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.loanId").value(loanId))
                .andExpect(jsonPath("$.data.riskGrade").exists())
                .andExpect(jsonPath("$.data.riskScore").exists())
                .andExpect(jsonPath("$.data.riskLevel").exists())
                .andExpect(jsonPath("$.data.modelVersion").value("1.0"));
    }

    @Test
    void testGetRiskScore_NotFound() throws Exception {
        mockMvc.perform(get(BASE_URL + "/99999")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void testGetHighRiskLoans_Success() throws Exception {
        mockMvc.perform(get(BASE_URL + "/high-risk/all")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void testGetHighRiskLoansByInstitution_Success() throws Exception {
        Long institutionId = testData.institution.getInstitutionId();

        mockMvc.perform(get(BASE_URL + "/high-risk/institution/" + institutionId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void testGetRiskDistribution_Success() throws Exception {
        Long institutionId = testData.institution.getInstitutionId();

        mockMvc.perform(get(BASE_URL + "/distribution/" + institutionId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.A").exists())
                .andExpect(jsonPath("$.data.B").exists())
                .andExpect(jsonPath("$.data.C").exists())
                .andExpect(jsonPath("$.data.D").exists());
    }

    @Test
    void testGetRiskBySector_Success() throws Exception {
        Long institutionId = testData.institution.getInstitutionId();

        mockMvc.perform(get(BASE_URL + "/sector/" + institutionId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isMap());
    }

    @Test
    void testRiskScoreExplanation_ContainsWeightAndFactors() throws Exception {
        Long loanId = testData.loans.get(0).getLoanId();

        mockMvc.perform(get(BASE_URL + "/" + loanId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.explanation.weights").exists())
                .andExpect(jsonPath("$.data.explanation.riskFactors").exists())
                .andExpect(jsonPath("$.data.explanation.incomeScore").exists())
                .andExpect(jsonPath("$.data.explanation.repaymentScore").exists())
                .andExpect(jsonPath("$.data.explanation.collateralScore").exists())
                .andExpect(jsonPath("$.data.explanation.sectorScore").exists())
                .andExpect(jsonPath("$.data.explanation.locationScore").exists());
    }

    @Test
    void testRiskGradeMapping_Correct() throws Exception {
        Long loanId = testData.loans.get(0).getLoanId();

        mockMvc.perform(get(BASE_URL + "/" + loanId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.riskLevel").value(anyOf(
                        equalTo("Low Risk"),
                        equalTo("Moderate"),
                        equalTo("High"),
                        equalTo("Very High")
                )));
    }
}

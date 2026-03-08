package com.risk.controller;

import com.risk.BaseIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class PortfolioControllerIntegrationTest extends BaseIntegrationTest {

    private static final String BASE_URL = "/api/portfolio";

    @Test
    void testGetPortfolioMetrics_Success() throws Exception {
        Long institutionId = testData.institution.getInstitutionId();

        mockMvc.perform(get(BASE_URL + "/metrics/" + institutionId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.par30").exists())
                .andExpect(jsonPath("$.data.par90").exists())
                .andExpect(jsonPath("$.data.sectorConcentration").exists())
                .andExpect(jsonPath("$.data.regionRiskIndex").exists())
                .andExpect(jsonPath("$.data.forecastDefaultRate").exists())
                .andExpect(jsonPath("$.data.totalActiveLoans").exists())
                .andExpect(jsonPath("$.data.totalPortfolioValue").exists());
    }

    @Test
    void testGetLatestMetrics_Success() throws Exception {
        Long institutionId = testData.institution.getInstitutionId();

        // First calculate metrics
        mockMvc.perform(post(BASE_URL + "/" + institutionId + "/recalculate")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        // Then get latest
        mockMvc.perform(get(BASE_URL + "/metrics/" + institutionId + "/latest")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.generatedAt").exists());
    }

    @Test
    void testGetRiskDistribution_Success() throws Exception {
        Long institutionId = testData.institution.getInstitutionId();

        mockMvc.perform(get(BASE_URL + "/risk-distribution/" + institutionId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.distribution.A").exists())
                .andExpect(jsonPath("$.data.distribution.B").exists())
                .andExpect(jsonPath("$.data.distribution.C").exists())
                .andExpect(jsonPath("$.data.distribution.D").exists())
                .andExpect(jsonPath("$.data.total").exists());
    }

    @Test
    void testGetSectorExposure_Success() throws Exception {
        Long institutionId = testData.institution.getInstitutionId();

        mockMvc.perform(get(BASE_URL + "/sector-exposure/" + institutionId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isMap())
                .andExpect(jsonPath("$.data['Manufacturing']").exists())
                .andExpect(jsonPath("$.data['Manufacturing'].amount").exists())
                .andExpect(jsonPath("$.data['Manufacturing'].percentage").exists());
    }

    @Test
    void testRecalculateMetrics_Success() throws Exception {
        Long institutionId = testData.institution.getInstitutionId();

        mockMvc.perform(post(BASE_URL + "/" + institutionId + "/recalculate")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.par30").exists())
                .andExpect(jsonPath("$.data.par90").exists())
                .andExpect(jsonPath("$.data.generatedAt").exists());
    }

    @Test
    void testPortfolioMetrics_IncludesAnalytics() throws Exception {
        Long institutionId = testData.institution.getInstitutionId();

        mockMvc.perform(get(BASE_URL + "/metrics/" + institutionId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.riskDistribution").exists())
                .andExpect(jsonPath("$.data.sectorExposure").exists())
                .andExpect(jsonPath("$.data.riskDistribution.distribution").exists())
                .andExpect(jsonPath("$.data.riskDistribution.total").exists());
    }

    @Test
    void testPAR_CalculatedCorrectly() throws Exception {
        Long institutionId = testData.institution.getInstitutionId();

        mockMvc.perform(get(BASE_URL + "/metrics/" + institutionId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.par30", greaterThanOrEqualTo(0.0)))
                .andExpect(jsonPath("$.data.par90", greaterThanOrEqualTo(0.0)))
                .andExpect(jsonPath("$.data.par30", lessThanOrEqualTo(100.0)))
                .andExpect(jsonPath("$.data.par90", lessThanOrEqualTo(100.0)));
    }

    @Test
    void testSectorConcentration_BetweenZeroAndHundred() throws Exception {
        Long institutionId = testData.institution.getInstitutionId();

        mockMvc.perform(get(BASE_URL + "/metrics/" + institutionId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.sectorConcentration", greaterThanOrEqualTo(0.0)))
                .andExpect(jsonPath("$.data.sectorConcentration", lessThanOrEqualTo(100.0)));
    }

    @Test
    void testForecastDefaultRate_Reasonable() throws Exception {
        Long institutionId = testData.institution.getInstitutionId();

        mockMvc.perform(get(BASE_URL + "/metrics/" + institutionId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.forecastDefaultRate", greaterThanOrEqualTo(0.0)))
                .andExpect(jsonPath("$.data.forecastDefaultRate", lessThanOrEqualTo(100.0)));
    }
}

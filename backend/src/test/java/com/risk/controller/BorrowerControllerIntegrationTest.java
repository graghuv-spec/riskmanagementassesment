package com.risk.controller;

import com.risk.BaseIntegrationTest;
import com.risk.request.CreateBorrowerRequest;
import com.risk.response.ApiResponse;
import com.risk.response.BorrowerResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class BorrowerControllerIntegrationTest extends BaseIntegrationTest {

    private static final String BASE_URL = "/api/borrowers";

    @Test
    void testCreateBorrower_Success() throws Exception {
        CreateBorrowerRequest request = CreateBorrowerRequest.builder()
                .institutionId(testData.institution.getInstitutionId())
                .fullName("New Borrower")
                .nationalId("NAT_NEW_001")
                .gender("Female")
                .age(28)
                .location("Urban")
                .businessSector("Technology")
                .monthlyIncome(new BigDecimal("6000.00"))
                .collateralValue(new BigDecimal("18000.00"))
                .build();

        mockMvc.perform(post(BASE_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(asJsonString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.fullName").value("New Borrower"))
                .andExpect(jsonPath("$.data.monthlyIncome").value(6000.00))
                .andExpect(jsonPath("$.data.businessSector").value("Technology"));
    }

    @Test
    void testGetBorrowerById_Success() throws Exception {
        Long borrowerId = testData.borrowers.get(0).getBorrowerId();

        mockMvc.perform(get(BASE_URL + "/" + borrowerId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.borrowerId").value(borrowerId))
                .andExpect(jsonPath("$.data.fullName").value("John Doe"))
                .andExpect(jsonPath("$.data.monthlyIncome").value(5000.00));
    }

    @Test
    void testGetBorrowerById_NotFound() throws Exception {
        mockMvc.perform(get(BASE_URL + "/99999")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void testGetBorrowersByInstitution_Success() throws Exception {
        Long institutionId = testData.institution.getInstitutionId();

        mockMvc.perform(get(BASE_URL + "/institution/" + institutionId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data", hasSize(greaterThanOrEqualTo(3))));
    }

    @Test
    void testGetBorrowersByBusinessSector_Success() throws Exception {
        mockMvc.perform(get(BASE_URL + "/sector/Manufacturing")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data", hasSize(greaterThan(0))))
                .andExpect(jsonPath("$.data[0].businessSector").value("Manufacturing"));
    }

    @Test
    void testGetBorrowersByLocation_Success() throws Exception {
        mockMvc.perform(get(BASE_URL + "/location/Urban")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data", hasSize(greaterThan(0))))
                .andExpect(jsonPath("$.data[0].location").value("Urban"));
    }

    @Test
    void testUpdateBorrower_Success() throws Exception {
        Long borrowerId = testData.borrowers.get(0).getBorrowerId();
        CreateBorrowerRequest request = CreateBorrowerRequest.builder()
                .institutionId(testData.institution.getInstitutionId())
                .fullName("Updated Name")
                .gender("Male")
                .age(36)
                .location("Semi-urban")
                .businessSector("Finance")
                .monthlyIncome(new BigDecimal("7000.00"))
                .collateralValue(new BigDecimal("20000.00"))
                .build();

        mockMvc.perform(put(BASE_URL + "/" + borrowerId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(asJsonString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.fullName").value("Updated Name"))
                .andExpect(jsonPath("$.data.monthlyIncome").value(7000.00))
                .andExpect(jsonPath("$.data.businessSector").value("Finance"));
    }

    @Test
    void testDeleteBorrower_Success() throws Exception {
        Long borrowerId = testData.borrowers.get(0).getBorrowerId();

        mockMvc.perform(delete(BASE_URL + "/" + borrowerId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        // Verify deletion
        mockMvc.perform(get(BASE_URL + "/" + borrowerId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGetBorrowerDetails_IncludesActiveLoanInfo() throws Exception {
        Long borrowerId = testData.borrowers.get(0).getBorrowerId();

        mockMvc.perform(get(BASE_URL + "/" + borrowerId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.activeLoansCount").value(1))
                .andExpect(jsonPath("$.data.totalOutstandingBalance").value(10000.00));
    }
}

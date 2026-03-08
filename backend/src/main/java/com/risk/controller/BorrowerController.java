package com.risk.controller;

import com.risk.request.CreateBorrowerRequest;
import com.risk.response.ApiResponse;
import com.risk.response.BorrowerResponse;
import com.risk.service.BorrowerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/borrowers")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class BorrowerController {

    private final BorrowerService borrowerService;

    /**
     * Create a new borrower
     */
    @PostMapping
    public ResponseEntity<ApiResponse<BorrowerResponse>> createBorrower(
            @RequestBody CreateBorrowerRequest request) {
        BorrowerResponse response = borrowerService.createBorrower(
                request.getInstitutionId(),
                request.getFullName(),
                request.getNationalId(),
                request.getGender(),
                request.getAge(),
                request.getLocation(),
                request.getBusinessSector(),
                request.getMonthlyIncome(),
                request.getCollateralValue()
        );
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Borrower created successfully", response));
    }

    /**
     * Get borrower by ID
     */
    @GetMapping("/{borrowerId}")
    public ResponseEntity<ApiResponse<BorrowerResponse>> getBorrowerById(
            @PathVariable Long borrowerId) {
        BorrowerResponse response = borrowerService.getBorrowerById(borrowerId);
        return ResponseEntity.ok(ApiResponse.success("Borrower retrieved successfully", response));
    }

    /**
     * Get all borrowers by institution
     */
    @GetMapping("/institution/{institutionId}")
    public ResponseEntity<ApiResponse<List<BorrowerResponse>>> getBorrowersByInstitution(
            @PathVariable Long institutionId) {
        List<BorrowerResponse> response = borrowerService.getBorrowersByInstitution(institutionId);
        return ResponseEntity.ok(ApiResponse.success("Borrowers retrieved successfully", response));
    }

    /**
     * Get borrowers by business sector
     */
    @GetMapping("/sector/{businessSector}")
    public ResponseEntity<ApiResponse<List<BorrowerResponse>>> getBorrowersByBusinessSector(
            @PathVariable String businessSector) {
        List<BorrowerResponse> response = borrowerService.getBorrowersByBusinessSector(businessSector);
        return ResponseEntity.ok(ApiResponse.success("Borrowers retrieved successfully", response));
    }

    /**
     * Get borrowers by location
     */
    @GetMapping("/location/{location}")
    public ResponseEntity<ApiResponse<List<BorrowerResponse>>> getBorrowersByLocation(
            @PathVariable String location) {
        List<BorrowerResponse> response = borrowerService.getBorrowersByLocation(location);
        return ResponseEntity.ok(ApiResponse.success("Borrowers retrieved successfully", response));
    }

    /**
     * Update borrower
     */
    @PutMapping("/{borrowerId}")
    public ResponseEntity<ApiResponse<BorrowerResponse>> updateBorrower(
            @PathVariable Long borrowerId,
            @RequestBody CreateBorrowerRequest request) {
        BorrowerResponse response = borrowerService.updateBorrower(
                borrowerId,
                request.getFullName(),
                request.getGender(),
                request.getAge(),
                request.getLocation(),
                request.getBusinessSector(),
                request.getMonthlyIncome(),
                request.getCollateralValue()
        );
        return ResponseEntity.ok(ApiResponse.success("Borrower updated successfully", response));
    }

    /**
     * Delete borrower
     */
    @DeleteMapping("/{borrowerId}")
    public ResponseEntity<ApiResponse<?>> deleteBorrower(
            @PathVariable Long borrowerId) {
        borrowerService.deleteBorrower(borrowerId);
        return ResponseEntity.ok(ApiResponse.success("Borrower deleted successfully", null));
    }
}

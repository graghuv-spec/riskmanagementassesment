package com.risk.service;

import com.risk.exception.ValidationException;
import com.risk.model.Borrower;
import com.risk.model.Institution;
import com.risk.repository.BorrowerRepository;
import com.risk.repository.InstitutionRepository;
import com.risk.repository.LoanRepository;
import com.risk.response.BorrowerResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class BorrowerService {

    private final BorrowerRepository borrowerRepository;
    private final InstitutionRepository institutionRepository;
    private final LoanRepository loanRepository;

    /**
     * Create a new borrower
     */
    public BorrowerResponse createBorrower(Long institutionId, String fullName, String nationalId,
                                          String gender, Integer age, String location, String businessSector,
                                          BigDecimal monthlyIncome, BigDecimal collateralValue) {
        // Verify institution exists
        Institution institution = institutionRepository.findById(institutionId)
                .orElseThrow(() -> new RuntimeException("Institution not found with id: " + institutionId));

        // Check for duplicate national ID within institution
        borrowerRepository.findByNationalId(nationalId)
                .ifPresent(b -> {
                    throw ValidationException.duplicateEntity("Borrower with National ID: " + nationalId);
                });

        Borrower borrower = Borrower.builder()
                .institution(institution)
                .fullName(fullName)
                .nationalId(nationalId)
                .gender(gender)
                .age(age)
                .location(location)
                .businessSector(businessSector)
                .monthlyIncome(monthlyIncome)
                .collateralValue(collateralValue)
                .build();

        Borrower savedBorrower = borrowerRepository.save(borrower);
        return mapToBorrowerResponse(savedBorrower);
    }

    /**
     * Get borrower by ID
     */
    public BorrowerResponse getBorrowerById(Long borrowerId) {
        Borrower borrower = borrowerRepository.findById(borrowerId)
                .orElseThrow(() -> new RuntimeException("Borrower not found with id: " + borrowerId));
        return mapToBorrowerResponse(borrower);
    }

    /**
     * Get all borrowers by institution
     */
    public List<BorrowerResponse> getBorrowersByInstitution(Long institutionId) {
        return borrowerRepository.findByInstitutionInstitutionId(institutionId)
                .stream()
                .map(this::mapToBorrowerResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get borrowers by sector
     */
    public List<BorrowerResponse> getBorrowersByBusinessSector(String businessSector) {
        return borrowerRepository.findByBusinessSector(businessSector)
                .stream()
                .map(this::mapToBorrowerResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get borrowers by location
     */
    public List<BorrowerResponse> getBorrowersByLocation(String location) {
        return borrowerRepository.findByLocation(location)
                .stream()
                .map(this::mapToBorrowerResponse)
                .collect(Collectors.toList());
    }

    /**
     * Update borrower information
     */
    public BorrowerResponse updateBorrower(Long borrowerId, String fullName, String gender,
                                          Integer age, String location, String businessSector,
                                          BigDecimal monthlyIncome, BigDecimal collateralValue) {
        Borrower borrower = borrowerRepository.findById(borrowerId)
                .orElseThrow(() -> new RuntimeException("Borrower not found with id: " + borrowerId));

        if (fullName != null) borrower.setFullName(fullName);
        if (gender != null) borrower.setGender(gender);
        if (age != null) borrower.setAge(age);
        if (location != null) borrower.setLocation(location);
        if (businessSector != null) borrower.setBusinessSector(businessSector);
        if (monthlyIncome != null) borrower.setMonthlyIncome(monthlyIncome);
        if (collateralValue != null) borrower.setCollateralValue(collateralValue);

        Borrower updatedBorrower = borrowerRepository.save(borrower);
        return mapToBorrowerResponse(updatedBorrower);
    }

    /**
     * Delete borrower
     */
    public void deleteBorrower(Long borrowerId) {
        borrowerRepository.deleteById(borrowerId);
    }

    /**
     * Map Borrower model to BorrowerResponse DTO
     */
    private BorrowerResponse mapToBorrowerResponse(Borrower borrower) {
        int activeLoansCount = borrower.getLoans() != null ?
                (int) borrower.getLoans().stream()
                        .filter(l -> "ACTIVE".equals(l.getStatus().toString()))
                        .count() : 0;

        BigDecimal totalOutstanding = borrower.getLoans() != null ?
                borrower.getLoans().stream()
                        .filter(l -> "ACTIVE".equals(l.getStatus().toString()))
                        .map(l -> l.getLoanAmount())
                        .reduce(BigDecimal.ZERO, BigDecimal::add) : BigDecimal.ZERO;

        return BorrowerResponse.builder()
                .borrowerId(borrower.getBorrowerId())
                .institutionId(borrower.getInstitution().getInstitutionId())
                .fullName(borrower.getFullName())
                .nationalId(borrower.getNationalId())
                .gender(borrower.getGender())
                .age(borrower.getAge())
                .location(borrower.getLocation())
                .businessSector(borrower.getBusinessSector())
                .monthlyIncome(borrower.getMonthlyIncome())
                .collateralValue(borrower.getCollateralValue())
                .activeLoansCount(activeLoansCount)
                .totalOutstandingBalance(totalOutstanding)
                .createdAt(borrower.getCreatedAt())
                .build();
    }
}

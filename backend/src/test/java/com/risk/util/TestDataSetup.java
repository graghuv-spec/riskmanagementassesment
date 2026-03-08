package com.risk.util;

import com.risk.model.*;
import com.risk.repository.*;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class TestDataSetup {

    private final InstitutionRepository institutionRepository;
    private final BorrowerRepository borrowerRepository;
    private final LoanRepository loanRepository;
    private final UserRepository userRepository;

    public TestDataSetup(InstitutionRepository institutionRepository,
                        BorrowerRepository borrowerRepository,
                        LoanRepository loanRepository,
                        UserRepository userRepository) {
        this.institutionRepository = institutionRepository;
        this.borrowerRepository = borrowerRepository;
        this.loanRepository = loanRepository;
        this.userRepository = userRepository;
    }

    /**
     * Create test institution
     */
    public Institution createTestInstitution() {
        Institution institution = Institution.builder()
                .name("Test Bank Ltd")
                .licenseNumber("LICENSE_TEST_001")
                .contactEmail("info@testbank.com")
                .subscriptionPlan("PREMIUM")
                .createdAt(LocalDateTime.now())
                .build();
        return institutionRepository.save(institution);
    }

    /**
     * Create test user
     */
    public User createTestUser(Institution institution) {
        User user = User.builder()
                .institution(institution)
                .name("Test User")
                .email("testuser@testbank.com")
                .role(User.UserRole.LOAN_OFFICER)
                .passwordHash("hashed_password_123")
                .mfaEnabled(false)
                .createdAt(LocalDateTime.now())
                .build();
        return userRepository.save(user);
    }

    /**
     * Create test borrower
     */
    public Borrower createTestBorrower(Institution institution, String fullName, String nationalId) {
        Borrower borrower = Borrower.builder()
                .institution(institution)
                .fullName(fullName)
                .nationalId(nationalId)
                .gender("Male")
                .age(35)
                .location("Urban")
                .businessSector("Manufacturing")
                .monthlyIncome(new BigDecimal("5000.00"))
                .collateralValue(new BigDecimal("15000.00"))
                .createdAt(LocalDateTime.now())
                .build();
        return borrowerRepository.save(borrower);
    }

    /**
     * Create test loan
     */
    public Loan createTestLoan(Borrower borrower, Institution institution, BigDecimal amount,
                               String status) {
        Loan loan = Loan.builder()
                .borrower(borrower)
                .institution(institution)
                .loanAmount(amount)
                .interestRate(new BigDecimal("12.5"))
                .tenureMonths(24)
                .disbursementDate(LocalDate.now())
                .status(Loan.LoanStatus.valueOf(status))
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        return loanRepository.save(loan);
    }

    /**
     * Create test data set
     */
    public TestDataBundle createTestDataBundle() {
        Institution institution = createTestInstitution();
        User user = createTestUser(institution);

        Borrower borrower1 = createTestBorrower(institution, "John Doe", "NAT001");
        Borrower borrower2 = createTestBorrower(institution, "Jane Smith", "NAT002");
        Borrower borrower3 = createTestBorrower(institution, "Bob Johnson", "NAT003");

        Loan loan1 = createTestLoan(borrower1, institution, new BigDecimal("10000.00"), "ACTIVE");
        Loan loan2 = createTestLoan(borrower1, institution, new BigDecimal("5000.00"), "CLOSED");
        Loan loan3 = createTestLoan(borrower2, institution, new BigDecimal("15000.00"), "ACTIVE");
        Loan loan4 = createTestLoan(borrower3, institution, new BigDecimal("8000.00"), "DEFAULTED");

        return new TestDataBundle(institution, user,
                List.of(borrower1, borrower2, borrower3),
                List.of(loan1, loan2, loan3, loan4));
    }

    /**
     * Data bundle for test setup
     */
    public static class TestDataBundle {
        public final Institution institution;
        public final User user;
        public final List<Borrower> borrowers;
        public final List<Loan> loans;

        public TestDataBundle(Institution institution, User user, List<Borrower> borrowers, List<Loan> loans) {
            this.institution = institution;
            this.user = user;
            this.borrowers = borrowers;
            this.loans = loans;
        }
    }
}

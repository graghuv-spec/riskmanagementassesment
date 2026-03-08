package com.risk.repository;

import com.risk.model.Borrower;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BorrowerRepository extends JpaRepository<Borrower, Long> {
    Optional<Borrower> findByNationalId(String nationalId);
    List<Borrower> findByInstitutionInstitutionId(Long institutionId);
    List<Borrower> findByBusinessSector(String businessSector);
    List<Borrower> findByLocation(String location);
}

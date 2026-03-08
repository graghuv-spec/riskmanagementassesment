package com.risk.repository;

import com.risk.model.Institution;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface InstitutionRepository extends JpaRepository<Institution, Long> {
    Optional<Institution> findByLicenseNumber(String licenseNumber);
    Optional<Institution> findByName(String name);
}

package com.medvault.repository;

import com.medvault.model.ProfessionalProfile;
import com.medvault.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProfessionalProfileRepository extends JpaRepository<ProfessionalProfile, Long> {

    // --- Existing Methods ---
    Optional<ProfessionalProfile> findByUserId(Long userId);
    Optional<ProfessionalProfile> findByLicenseNumber(String licenseNumber);
    Optional<ProfessionalProfile> findByUser(User user);
    List<ProfessionalProfile> findByVerifiedTrue();
    // --- CORRECTED Methods for the 'verified' field ---

    /**
     * Counts all profiles where the 'verified' field is false.
     */
    long countByVerifiedFalse();

    /**
     * Finds all profiles where the 'verified' field is false.
     */
    List<ProfessionalProfile> findByVerifiedFalse();
}
// In PatientProfileRepository.java
package com.medvault.repository;

import com.medvault.model.PatientProfile;
import com.medvault.model.User; // Import the User class
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PatientProfileRepository extends JpaRepository<PatientProfile, Long> {
    
    Optional<PatientProfile> findByUserId(Long userId);
   // Optional<PatientProfile> findByUserId(Long userId);
    // ✅ ADD THIS LINE - It makes the repository more flexible
    Optional<PatientProfile> findByUser(User user);
    List<PatientProfile> findAllByUser_IdIn(List<Long> userIds);
}
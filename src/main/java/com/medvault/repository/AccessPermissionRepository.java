// In src/main/java/com/medvault/repository/AccessPermissionRepository.java
package com.medvault.repository;

import com.medvault.model.AccessPermission;
import com.medvault.model.PermissionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AccessPermissionRepository extends JpaRepository<AccessPermission, Long> {
    
    // Find requests for a patient's dashboard
    List<AccessPermission> findByPatientIdAndStatus(Long patientId, PermissionStatus status);

    // Check if a specific permission already exists
    Optional<AccessPermission> findByPatientIdAndDoctorId(Long patientId, Long doctorId);

    // The key method for checking access
    boolean existsByPatientIdAndDoctorIdAndStatus(Long patientId, Long doctorId, PermissionStatus status);
}
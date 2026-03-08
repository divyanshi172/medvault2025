package com.medvault.service;

import com.medvault.exception.ResourceNotFoundException;
import com.medvault.model.AccessPermission;
import com.medvault.model.PermissionStatus;
import com.medvault.model.User;
import com.medvault.repository.AccessPermissionRepository;
import com.medvault.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PermissionService {

    @Autowired private AccessPermissionRepository permissionRepository;
    @Autowired private UserRepository userRepository;

    public AccessPermission requestAccess(Long doctorId, Long patientId) {
        // Prevent duplicate requests
        if (permissionRepository.findByPatientIdAndDoctorId(patientId, doctorId).isPresent()) {
            throw new IllegalStateException("Access request already exists.");
        }
        
        User doctor = userRepository.findById(doctorId).orElseThrow(() -> new ResourceNotFoundException("Doctor not found with ID: " + doctorId));
        User patient = userRepository.findById(patientId).orElseThrow(() -> new ResourceNotFoundException("Patient not found with ID: " + patientId));

        AccessPermission permission = new AccessPermission();
        permission.setDoctor(doctor);
        permission.setPatient(patient);
        permission.setStatus(PermissionStatus.PENDING);
        
        return permissionRepository.save(permission);
    }

    public List<AccessPermission> getPendingRequestsForPatient(Long patientId) {
        return permissionRepository.findByPatientIdAndStatus(patientId, PermissionStatus.PENDING);
    }
 // In src/main/java/com/medvault/service/PermissionService.java

 // ... keep all your other methods like approveRequest, etc. ...

 // ⬇️ REPLACE YOUR CURRENT hasAccess METHOD WITH THIS ONE ⬇️
 public boolean hasAccess(Long doctorId, Long patientId) {
     System.out.println("\n--- Inside PermissionService.hasAccess ---");
     System.out.println("Checking if Doctor (User ID): " + doctorId + " has access to Patient (User ID): " + patientId);

     // Call the repository method and store the result
     boolean permissionExists = permissionRepository.existsByPatientIdAndDoctorIdAndStatus(patientId, doctorId, PermissionStatus.APPROVED);
     
     // Print the result from the database query
     System.out.println("Result from database query (permissionRepository.exists...): " + permissionExists);
     System.out.println("--- End of PermissionService Check ---");

     return permissionExists;
 }
    public AccessPermission approveRequest(Long permissionId, Long currentPatientId) {
        AccessPermission permission = permissionRepository.findById(permissionId)
        		.orElseThrow(() -> new ResourceNotFoundException("Permission request not found with ID: " + permissionId));
        
        if (!permission.getPatient().getId().equals(currentPatientId)) {
            throw new AccessDeniedException("You do not have permission to approve this request.");
        }

        permission.setStatus(PermissionStatus.APPROVED);
        permission.setActionTimestamp(LocalDateTime.now());
        return permissionRepository.save(permission);
    }

    // This method correctly expects two User IDs.
   
}
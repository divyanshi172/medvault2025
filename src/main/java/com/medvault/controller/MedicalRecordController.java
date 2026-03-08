// REPLACE THE ENTIRE FILE: src/main/java/com/medvault/controller/MedicalRecordController.java
package com.medvault.controller;

import com.medvault.dto.CreateMedicalRecordRequest;
import com.medvault.dto.MedicalRecordDto;
import com.medvault.exception.ResourceNotFoundException;
import com.medvault.model.PatientProfile;
import com.medvault.repository.PatientProfileRepository;
import com.medvault.security.UserPrincipal;
import com.medvault.service.MedicalRecordService;
import com.medvault.service.PermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/medical-records")
@RequiredArgsConstructor
public class MedicalRecordController {

    private final MedicalRecordService medicalRecordService;
    // ✅ FIX: Inject the services needed for the security check
    private final PermissionService permissionService;
    private final PatientProfileRepository patientProfileRepository;

    @PostMapping
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<MedicalRecordDto> createRecord(
            @RequestBody CreateMedicalRecordRequest request,
            @AuthenticationPrincipal UserPrincipal doctor) {
        MedicalRecordDto newRecord = medicalRecordService.createMedicalRecord(doctor.getId(), request);
        return ResponseEntity.ok(newRecord);
    }

    /**
     * ✅ FIX: This is the corrected, secure method for getting a patient's records.
     */
    @GetMapping("/patient/{patientProfileId}")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<List<MedicalRecordDto>> getRecordsForPatient(
            @PathVariable Long patientProfileId, 
            @AuthenticationPrincipal UserPrincipal doctor) {

        // Step 1: Get the PatientProfile to find the associated User ID
        PatientProfile patientProfile = patientProfileRepository.findById(patientProfileId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient profile not found with ID: " + patientProfileId));
        Long patientUserId = patientProfile.getUser().getId();

        // Step 2: Perform the security check using the User IDs
        if (!permissionService.hasAccess(doctor.getId(), patientUserId)) {
            throw new AccessDeniedException("You do not have permission to view this patient's records.");
        }
        
        // Step 3: If security passes, fetch the records using the Patient Profile ID
        List<MedicalRecordDto> records = medicalRecordService.getRecordsForPatient(patientProfileId);
        return ResponseEntity.ok(records);
    }

    @PutMapping("/{recordId}")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<MedicalRecordDto> updateRecord(
            @PathVariable Long recordId,
            @RequestBody CreateMedicalRecordRequest request,
            @AuthenticationPrincipal UserPrincipal doctor) {
        MedicalRecordDto updatedRecord = medicalRecordService.updateMedicalRecord(recordId, doctor.getId(), request);
        return ResponseEntity.ok(updatedRecord);
    }

    @DeleteMapping("/{recordId}")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<Void> deleteRecord(
            @PathVariable Long recordId,
            @AuthenticationPrincipal UserPrincipal doctor) {
        medicalRecordService.deleteMedicalRecord(recordId, doctor.getId());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/my-records")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<List<MedicalRecordDto>> getMyRecords(@AuthenticationPrincipal UserPrincipal patient) {
        List<MedicalRecordDto> records = medicalRecordService.getMyRecordsForPatient(patient.getId());
        return ResponseEntity.ok(records);
    }
}
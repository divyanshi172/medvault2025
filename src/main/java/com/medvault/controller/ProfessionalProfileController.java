// In: com.medvault.controller.ProfessionalProfileController.java

package com.medvault.controller;

import com.medvault.dto.ProfessionalProfileRequest;
import com.medvault.model.ProfessionalProfile;
import com.medvault.security.UserPrincipal; // <-- It will now be recognized
import com.medvault.service.ProfessionalProfileService;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/profiles")
public class ProfessionalProfileController {

    @Autowired
    private ProfessionalProfileService profileService;

    /**
     * Endpoint for a doctor to create or update their professional profile.
     * @PreAuthorize ensures only users with the 'DOCTOR' role can call this.
     */
    @GetMapping("/verification-status")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<?> getVerificationStatus(@AuthenticationPrincipal UserPrincipal currentUser) {
        // We return the whole profile or just the status field
        return ResponseEntity.ok(profileService.getVerificationStatus(currentUser.getId()));
    }

    // ✅ ADD THIS METHOD (Fixes the upload)
    @PostMapping("/upload-docs")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<?> uploadDocs(
            @RequestParam("license") MultipartFile license,
            @RequestParam("idProof") MultipartFile idProof,
            @RequestParam("degree") MultipartFile degree,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        try {
            profileService.uploadDocuments(currentUser.getId(), license, idProof, degree);
            return ResponseEntity.ok(Map.of("message", "Documents uploaded successfully"));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Upload failed: " + e.getMessage());
        }
    }
    @PostMapping("/doctor")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<ProfessionalProfile> createOrUpdateDoctorProfile(
            @RequestBody ProfessionalProfileRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser) {

        // This now works perfectly because of the fix in Step 2.
        Long doctorId = currentUser.getId();

        ProfessionalProfile savedProfile = profileService.createOrUpdateProfile(doctorId, request);

        return ResponseEntity.ok(savedProfile);
    }
}
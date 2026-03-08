// File: src/main/java/com/medvault/controller/PatientDocumentController.java
package com.medvault.controller;

import com.medvault.dto.PatientDocumentDto;
import com.medvault.model.PatientDocument;
import com.medvault.security.UserPrincipal;
import com.medvault.service.PatientDocumentService;
import com.medvault.service.PermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

// ✅ ADD THESE IMPORTS FOR THE FIX
import com.medvault.exception.ResourceNotFoundException;
import com.medvault.model.PatientProfile;
import com.medvault.repository.PatientProfileRepository;

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class PatientDocumentController {

    private final PatientDocumentService documentService;
    private final PermissionService permissionService;
    // ✅ INJECT THE REPOSITORY NEEDED FOR THE FIX
    private final PatientProfileRepository patientProfileRepository;

    // ... your /upload and /my-documents methods are fine, keep them ...
    @PostMapping("/upload")
    @PreAuthorize("hasRole('PATIENT')")
    // ✅ CHANGE THE RETURN TYPE in the ResponseEntity
    public ResponseEntity<PatientDocumentDto> uploadDocument(
            @RequestParam("file") MultipartFile file,
            @RequestParam("category") String category,
            @AuthenticationPrincipal UserPrincipal patient) {
        
        // This line now correctly receives the DTO from the service
        PatientDocumentDto uploadedDocumentDto = documentService.uploadDocument(file, category, patient.getId());
        
        // Return the DTO in the response
        return ResponseEntity.ok(uploadedDocumentDto);
    }


    @GetMapping("/my-documents")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<List<PatientDocumentDto>> getMyDocuments(@AuthenticationPrincipal UserPrincipal patient) {
        List<PatientDocumentDto> documents = documentService.getDocumentsForPatient(patient.getId());
        return ResponseEntity.ok(documents);
    }


    // ⬇️ THIS IS THE METHOD WE ARE FIXING ⬇️
    @GetMapping("/patient/{patientProfileId}")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<List<PatientDocumentDto>> getPatientDocuments(
            @PathVariable Long patientProfileId,
            @AuthenticationPrincipal UserPrincipal doctor) {
        
        // ✅ THE FINAL FIX PATTERN ✅
        // Step 1: Look up the PatientProfile using the ID from the URL.
        PatientProfile patientProfile = patientProfileRepository.findById(patientProfileId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient profile not found with ID: " + patientProfileId));
        Long patientUserId = patientProfile.getUser().getId(); // Get the associated User ID.

        // Step 2: Perform the security check using the correct User IDs.
        if (!permissionService.hasAccess(doctor.getId(), patientUserId)) {
            throw new AccessDeniedException("You do not have permission to view this patient's documents.");
        }
        
        // Step 3: If security passes, fetch the documents using the correct User ID.
        List<PatientDocumentDto> documents = documentService.getDocumentsForPatient(patientUserId);
        return ResponseEntity.ok(documents);
    }

    // ... your /download and /delete methods are fine, keep them ...
    @GetMapping("/download/{documentId}")
    @PreAuthorize("hasRole('PATIENT') or hasRole('DOCTOR')")
    public ResponseEntity<Resource> downloadDocument(
            @PathVariable Long documentId,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        Resource resource = documentService.getDocumentAsResource(documentId, currentUser.getId());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }

    @DeleteMapping("/{documentId}")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<Map<String, String>> deleteDocument(
            @PathVariable Long documentId,
            @AuthenticationPrincipal UserPrincipal patient) {
        documentService.deleteDocument(documentId, patient.getId());
        return ResponseEntity.ok(Map.of("message", "Document deleted successfully."));
    }
}
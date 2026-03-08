package com.medvault.service;

import com.medvault.dto.PatientDocumentDto;
import com.medvault.exception.ResourceNotFoundException;
import com.medvault.model.PatientDocument;
import com.medvault.model.User;
import com.medvault.repository.PatientDocumentRepository;
import com.medvault.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PatientDocumentService {

    private final PatientDocumentRepository documentRepository;
    private final UserRepository userRepository;
    private final LocalStorageService localStorageService;
    private final PermissionService permissionService;
    private final UserMapper userMapper;
    
    /**
     * Retrieves a document as a resource with full security checks for both patients and doctors.
     */
    public Resource getDocumentAsResource(Long documentId, Long currentUserId) {
        PatientDocument document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found with ID: " + documentId));
        
        User currentUser = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + currentUserId));

        // ✅ FIX: Get the User object directly from the document.
        User patientOwner = document.getPatient();
        if (patientOwner == null) {
            throw new AccessDeniedException("This document is not linked to a valid patient.");
        }
        
        Long patientOwnerUserId = patientOwner.getId();

        // Check A: Is the current user the patient who owns the document?
        if (patientOwnerUserId.equals(currentUserId)) {
            return localStorageService.loadFileAsResource(document.getStorageKey());
        }

        // Check B: Is the user a doctor with permission for this patient?
        boolean isDoctor = currentUser.getRoles().stream()
                .anyMatch(role -> role.getName().name().equals("ROLE_DOCTOR"));

        if (isDoctor) {
            // Pass the correct User IDs to the permission service.
            boolean hasPermission = permissionService.hasAccess(currentUserId, patientOwnerUserId);
            if (hasPermission) {
                return localStorageService.loadFileAsResource(document.getStorageKey());
            }
        }

        // If all checks fail, deny access.
        throw new AccessDeniedException("You do not have permission to access this document.");
    }

    /**
     * Uploads a document for a patient.
     */
 // File: PatientDocumentService.java
    public PatientDocumentDto uploadDocument(MultipartFile file, String category, Long patientUserId) {
        User patientUser = userRepository.findById(patientUserId)
            .orElseThrow(() -> new ResourceNotFoundException("Patient not found with User ID: " + patientUserId));

        String filename = localStorageService.storeFile(file);

        PatientDocument doc = new PatientDocument();
        doc.setPatient(patientUser);
        doc.setStorageKey(filename);
        doc.setFileType(file.getContentType());
        doc.setCategory(category);

        // First, save the entity to the database
        PatientDocument savedDoc = documentRepository.save(doc);

        // ✅ THEN, convert the saved entity to a DTO and return it
        return convertToDto(savedDoc);
    }

    // ... (your other methods like getDocumentAsResource, deleteDocument, etc. are fine)

    /**
     * This existing helper method is perfect for the job. No changes needed here.
     */
    private PatientDocumentDto convertToDto(PatientDocument doc) {
        PatientDocumentDto dto = new PatientDocumentDto();
        dto.setId(doc.getId());
        dto.setCategory(doc.getCategory());
        dto.setFileType(doc.getFileType());
        dto.setStorageKey(doc.getStorageKey());
        dto.setUploadTimestamp(doc.getUploadTimestamp());
        return dto;
    }
    
    /**
     * Deletes a document, ensuring the user is the owner.
     */
    @Transactional
    public void deleteDocument(Long documentId, Long currentUserId) {
        PatientDocument doc = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found with ID: " + documentId));

        // ✅ FIX: Correctly get the owner's User ID and compare it.
        if (!doc.getPatient().getId().equals(currentUserId)) {
            throw new AccessDeniedException("You do not have permission to delete this document.");
        }

        localStorageService.deleteFile(doc.getStorageKey());
        documentRepository.delete(doc);
    }
    
    /**
     * Gets document metadata for a specific patient.
     * NOTE: This method now expects a patient's USER ID, not a profile ID.
     */
    @Transactional(readOnly = true)
    public List<PatientDocumentDto> getDocumentsForPatient(Long patientUserId) {
        // The repository method finds documents by the patient's User ID.
        List<PatientDocument> documents = documentRepository.findByPatientId(patientUserId);
        return documents.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

//    private PatientDocumentDto convertToDto(PatientDocument doc) {
//        PatientDocumentDto dto = new PatientDocumentDto();
//        dto.setId(doc.getId());
//        dto.setCategory(doc.getCategory());
//        dto.setFileType(doc.getFileType());
//        dto.setStorageKey(doc.getStorageKey()); 
//        dto.setUploadTimestamp(doc.getUploadTimestamp());
//        return dto;
//    }
}
package com.medvault.service;

import com.medvault.dto.ProfessionalProfileRequest;
import com.medvault.model.ProfessionalProfile;
import com.medvault.model.User;
import com.medvault.model.VerificationStatus;
import com.medvault.repository.ProfessionalProfileRepository;
import com.medvault.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.HashMap;
import java.util.Map;

@Service
public class ProfessionalProfileService {

    @Autowired
    private ProfessionalProfileRepository profileRepository;

    @Autowired
    private UserRepository userRepository;

    // ✅ Define ONE consistent upload folder location
    private final Path rootLocation = Paths.get("uploads");

    // Constructor to ensure the upload directory exists when the Service starts
    public ProfessionalProfileService() {
        try {
            Files.createDirectories(rootLocation);
        } catch (IOException e) {
            throw new RuntimeException("Could not initialize storage location", e);
        }
    }

    // --- 1. Create / Update Profile Logic ---
    @Transactional
    public ProfessionalProfile createOrUpdateProfile(Long userId, ProfessionalProfileRequest request) {
        User doctor = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        ProfessionalProfile profile = profileRepository.findByUserId(userId)
                .orElse(new ProfessionalProfile());

        profile.setUser(doctor);
        profile.setLicenseNumber(request.getLicenseNumber());
        profile.setSpecialization(request.getSpecialization());
        profile.setYearsOfExperience(request.getYearsOfExperience());
        profile.setHospitalName(request.getHospitalName());
        profile.setClinicAddress(request.getClinicAddress());
        profile.setQualifications(request.getQualifications());
        profile.setAbout(request.getAbout());
        profile.setConsultationFee(request.getConsultationFee());

        return profileRepository.save(profile);
    }

    // --- 2. Document Upload Logic ---
    // --- 2. Document Upload Logic (FIXED) ---
    @Transactional
    public void uploadDocuments(Long userId, MultipartFile license, MultipartFile idProof, MultipartFile degree) {
        
        // 1. Get the User
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User account not found"));

        // 2. ✅ FIX: Find OR CREATE the profile if it doesn't exist yet
        ProfessionalProfile profile = profileRepository.findByUserId(userId)
                .orElse(new ProfessionalProfile());
        
        // Ensure the profile is linked to the user
        if (profile.getUser() == null) {
            profile.setUser(user);
        }

        try {
            // Save License
            if (license != null && !license.isEmpty()) {
                String filename = saveFile(license, userId + "_license");
                profile.setLicenseDocumentPath(filename);
            }
            
            // Save ID Proof
            if (idProof != null && !idProof.isEmpty()) {
                String filename = saveFile(idProof, userId + "_idProof");
                profile.setIdProofDocumentPath(filename);
            }

            // Save Degree
            if (degree != null && !degree.isEmpty()) {
                String filename = saveFile(degree, userId + "_degree");
                profile.setDegreeDocumentPath(filename);
            }

            // Update Status to PENDING so Admin sees it
            profile.setVerificationStatus(VerificationStatus.PENDING);
            profile.setRejectionReason(null); 
            
            profileRepository.save(profile);
            
        } catch (IOException e) {
            throw new RuntimeException("Failed to store files: " + e.getMessage());
        }
    }

    // --- Helper Method to Save File ---
    private String saveFile(MultipartFile file, String prefix) throws IOException {
        // Create unique filename: "userId_license_originalName.jpg"
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) originalFilename = "file";
        
        // Sanitize filename
        String safeFilename = prefix + "_" + System.currentTimeMillis() + "_" + originalFilename.replaceAll("[^a-zA-Z0-9.-]", "_");
        
        Path destinationFile = this.rootLocation.resolve(safeFilename).normalize().toAbsolutePath();

        // Security check: ensure writing inside target directory
        if (!destinationFile.getParent().equals(this.rootLocation.toAbsolutePath())) {
            throw new IOException("Cannot store file outside current directory.");
        }

        // Copy file (Overwrite if exists)
        try (var inputStream = file.getInputStream()) {
            Files.copy(inputStream, destinationFile, StandardCopyOption.REPLACE_EXISTING);
        }
        
        return safeFilename;
    }

    // --- 3. Get Verification Status ---
    public Map<String, Object> getVerificationStatus(Long userId) {
        // Return default status if profile doesn't exist yet
        ProfessionalProfile profile = profileRepository.findByUserId(userId).orElse(null);
        
        if (profile == null) {
            Map<String, Object> response = new HashMap<>();
            response.put("verificationStatus", "NOT_UPLOADED"); // String matching your Enum/Frontend check
            response.put("rejectionReason", "");
            return response;
        }

        VerificationStatus status = profile.getVerificationStatus();
        if (status == null) {
            status = VerificationStatus.NOT_UPLOADED;
        }

        String reason = profile.getRejectionReason();
        if (reason == null) reason = "";

        Map<String, Object> response = new HashMap<>();
        response.put("verificationStatus", status);
        response.put("rejectionReason", reason);
        
        return response;
    }
}
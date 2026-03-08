package com.medvault.dto;

import com.medvault.model.ProfessionalProfile;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class DoctorResponseDto {

    // These are the fields the frontend will receive
    private Long id;
    private String name;
    private String email;
    private String specialization;
    private String licenseNumber;
    private boolean verified;

    // ✅ ADD THE MISSING FIELDS HERE
    private Integer yearsOfExperience;
    private String hospitalName;
    private Double consultationFee;
    private String licenseDocumentPath;
    private String idProofDocumentPath;
    private String degreeDocumentPath;
    /**
     * The mapping constructor that builds the DTO from the entity.
     */
    public DoctorResponseDto(ProfessionalProfile profile) {
        // ❌ OLD (WRONG): this.id = profile.getId(); 
        
        // ✅ NEW (CORRECT): Use the User's ID
        if (profile.getUser() != null) {
            this.id = profile.getUser().getId(); // This will now be 2
            this.name = profile.getUser().getName();
            this.email = profile.getUser().getEmail();
        }

        this.specialization = profile.getSpecialization();
        this.licenseNumber = profile.getLicenseNumber();
        this.verified = profile.isVerified();
        this.yearsOfExperience = profile.getYearsOfExperience();
        this.hospitalName = profile.getHospitalName();
        this.consultationFee = profile.getConsultationFee();
        this.licenseDocumentPath = profile.getLicenseDocumentPath();
        this.idProofDocumentPath = profile.getIdProofDocumentPath();
        this.degreeDocumentPath = profile.getDegreeDocumentPath();
    }
    }

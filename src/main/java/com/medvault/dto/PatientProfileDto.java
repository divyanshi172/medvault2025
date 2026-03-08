package com.medvault.dto;

import com.medvault.model.PatientProfile;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Data // This adds all getters, setters, toString, etc.
@NoArgsConstructor // This adds the default constructor
public class PatientProfileDto {

    private Long id;
    private String phoneNumber;
    private LocalDate dateOfBirth;
    private String gender;
    private String bloodGroup;
    private String medicalConditions;
    private String currentMedications;
    private String emergencyContactName;
    private String emergencyContactPhone;
    
    // This will hold the nested user name and email
    private UserDto user;

    /**
     * ✅ NEW: A mapping constructor to easily convert a PatientProfile entity to this DTO.
     * This is the key to making the service layer logic simple.
     */
    public PatientProfileDto(PatientProfile profile) {
        this.id = profile.getId();
        this.phoneNumber = profile.getPhoneNumber();
        this.dateOfBirth = profile.getDateOfBirth();
        this.gender = profile.getGender() != null ? profile.getGender().name() : null;
        this.bloodGroup = profile.getBloodGroup();
        this.medicalConditions = profile.getMedicalConditions();
        this.currentMedications = profile.getCurrentMedications();
        this.emergencyContactName = profile.getEmergencyContactName();
        this.emergencyContactPhone = profile.getEmergencyContactPhone();

        // Safely map the nested user details
        if (profile.getUser() != null) {
            this.user = new UserDto(
                profile.getUser().getName(), // Assuming User has a getName() method
                profile.getUser().getEmail()
            );
        }
    }
    
    // ✅ All manual getters and setters have been removed. Lombok handles them.
}
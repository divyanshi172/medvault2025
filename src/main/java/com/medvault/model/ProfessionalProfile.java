package com.medvault.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import com.fasterxml.jackson.annotation.JsonBackReference;
import java.time.LocalDateTime;

@Entity
@Table(name = "professional_profiles")
@Data // This handles all getters, setters, toString, etc.
@NoArgsConstructor
@AllArgsConstructor
public class ProfessionalProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    @JsonBackReference("user-professionalProfile") 
    private User user;
    
    @Column(name = "license_number", unique = true)
    private String licenseNumber;
    
    private String specialization;
 
    @Column(name = "years_of_experience")
    private Integer yearsOfExperience;
    
    @Column(name = "hospital_name")
    private String hospitalName;
    
    @Column(name = "clinic_address")
    private String clinicAddress;
    
    @Column(length = 1000)
    private String qualifications;
    
    @Column(length = 500)
    private String about;
    
    @Column(name = "consultation_fee")
    private Double consultationFee;
    
    // The field name is 'verified'. Lombok will create a getter named 'isVerified()'.
    @Column(name = "is_verified")
    private boolean verified = false; 

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    
    private String licenseDocumentPath;
    private String idProofDocumentPath;
    private String degreeDocumentPath;

    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status")
    private VerificationStatus verificationStatus = VerificationStatus.NOT_UPLOADED;

    @Column(length = 500)
    private String rejectionReason;
    // ✅ ALL MANUAL GETTERS AND SETTERS HAVE BEEN REMOVED.
}
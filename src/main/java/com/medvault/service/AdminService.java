package com.medvault.service;

import com.medvault.dto.AdminStatsDto;
import com.medvault.dto.DoctorResponseDto;
import com.medvault.dto.PatientProfileDto;
import com.medvault.exception.ResourceNotFoundException;
import com.medvault.model.AppointmentStatus;
import com.medvault.model.PatientProfile;
import com.medvault.model.ProfessionalProfile;
import com.medvault.model.User;
import com.medvault.model.VerificationStatus;
import com.medvault.repository.AppointmentRepository;
import com.medvault.repository.PatientProfileRepository;
import com.medvault.repository.ProfessionalProfileRepository;
import com.medvault.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final AppointmentRepository appointmentRepository;
    private final PatientProfileRepository patientRepository;
    private final ProfessionalProfileRepository doctorRepository;
    private final UserRepository userRepository;
    
    private final EmailService emailService;

    // --- 1. Get Pending Docs ---
    public List<ProfessionalProfile> getPendingVerificationDoctors() {
        return doctorRepository.findAll().stream()
                .filter(p -> p.getVerificationStatus() == VerificationStatus.PENDING)
                .collect(Collectors.toList());
    }

    // --- 2. Verify Logic (Updates Status + Sends Email) ---
    @Transactional
    public void verifyDoctorDocuments(Long doctorId, String status, String reason) {
        
        // ✅ CORRECT: Finds profile by USER ID (since Frontend sends User ID)
        ProfessionalProfile profile = doctorRepository.findByUserId(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor profile not found for User ID: " + doctorId));
        
        User user = profile.getUser(); 

        if ("APPROVED".equalsIgnoreCase(status)) {
            profile.setVerificationStatus(VerificationStatus.APPROVED);
            profile.setVerified(true);
            profile.setRejectionReason(null);
            
            if (emailService != null) {
                emailService.sendVerificationStatusEmail(user.getEmail(), user.getFullName(), true, null);
            }

        } else if ("REJECTED".equalsIgnoreCase(status)) {
            profile.setVerificationStatus(VerificationStatus.REJECTED);
            profile.setVerified(false);
            profile.setRejectionReason(reason);
            
            if (emailService != null) {
                emailService.sendVerificationStatusEmail(user.getEmail(), user.getFullName(), false, reason);
            }
        }

        doctorRepository.save(profile);
    }

    // --- 3. Admin Stats ---
    public AdminStatsDto getAdminStats() {
        long totalAppointments = appointmentRepository.count();
        long totalPatients = patientRepository.count();
        long totalDoctors = doctorRepository.count();
        long pendingDoctors = doctorRepository.countByVerifiedFalse();
        long pendingAppointments = appointmentRepository.countByStatus(AppointmentStatus.PENDING);

        return new AdminStatsDto(
            totalAppointments,
            totalPatients,
            totalDoctors,
            pendingDoctors,
            pendingAppointments
        );
    }

    // --- 4. Remove Patient ---
    @Transactional
    public void removePatient(Long patientProfileId) {
        PatientProfile patientProfile = patientRepository.findById(patientProfileId)
            .orElseThrow(() -> new ResourceNotFoundException("Patient profile not found with id: " + patientProfileId));

        User user = patientProfile.getUser();
        if (user != null) {
            userRepository.delete(user); // Cascades delete
        } else {
            patientRepository.delete(patientProfile); 
        }
    }

    // --- 5. Get All Patients ---
    public List<PatientProfileDto> getAllPatients() {
        return patientRepository.findAll()
                .stream()
                .map(PatientProfileDto::new)
                .collect(Collectors.toList());
    }

    // --- 6. Get All Doctors ---
    public List<DoctorResponseDto> getAllDoctors() {
        return doctorRepository.findAll()
                .stream()
                .map(DoctorResponseDto::new)
                .collect(Collectors.toList());
    }
}
package com.medvault.service;

import com.medvault.dto.DoctorResponseDto;
import com.medvault.dto.PatientProfileDto;
import com.medvault.dto.UserDto;
import com.medvault.model.AppointmentStatus;
import com.medvault.model.PatientProfile;
import com.medvault.model.User;
import com.medvault.repository.AppointmentRepository;
import com.medvault.repository.ProfessionalProfileRepository; // ✅ ADD THIS IMPORT
import com.medvault.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DoctorService {

    // ✅ FIX: Add ProfessionalProfileRepository as a dependency
    private final UserRepository userRepository;
    private final ProfessionalProfileRepository professionalProfileRepository;
    private final AppointmentRepository appointmentRepository;

    /**
     * ✅ FIX: Add this method back.
     * This version is for patients and returns ONLY verified doctors.
     */
    public List<DoctorResponseDto> getAllDoctors() {
        // Fetch only verified profiles from the database
        return professionalProfileRepository.findByVerifiedTrue()
                .stream()
                .map(DoctorResponseDto::new) // Convert each profile to a DTO
                .collect(Collectors.toList());
    }

    /**
     * Gets a unique list of patients for a specific logged-in doctor.
     */
    public List<PatientProfileDto> getMyPatients(Long doctorId) {
        // ... (This method is correct, no changes needed here)
        List<AppointmentStatus> confirmedStatuses = List.of(AppointmentStatus.APPROVED, AppointmentStatus.COMPLETED);
        List<Long> patientUserIds = appointmentRepository.findDistinctPatientIdsByDoctorIdAndStatusIn(doctorId, confirmedStatuses);

        if (patientUserIds.isEmpty()) {
            return Collections.emptyList();
        }

        List<User> uniquePatients = userRepository.findAllById(patientUserIds);

        return uniquePatients.stream()
                .map(this::mapUserToPatientProfileDto)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }
    
    /**
     * Helper method to map a User entity to a PatientProfileDto.
     */
    private PatientProfileDto mapUserToPatientProfileDto(User patientUser) {
        // ... (This method is correct, no changes needed here)
        if (patientUser == null || patientUser.getPatientProfile() == null) {
            return null;
        }

        PatientProfile profile = patientUser.getPatientProfile();
        PatientProfileDto dto = new PatientProfileDto();
        dto.setId(profile.getId());

        UserDto userDto = new UserDto();
        userDto.setName(patientUser.getFirstName() + " " + patientUser.getLastName());
        userDto.setEmail(patientUser.getEmail());
        dto.setUser(userDto);
        
        dto.setPhoneNumber(profile.getPhoneNumber());
        dto.setDateOfBirth(profile.getDateOfBirth());
        dto.setGender(profile.getGender() != null ? profile.getGender().name() : null);
        dto.setBloodGroup(profile.getBloodGroup());

        return dto;
    }
}
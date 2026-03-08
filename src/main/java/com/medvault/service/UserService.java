// File: src/main/java/com/medvault/service/UserService.java

package com.medvault.service;

import com.medvault.dto.PatientProfileDto;
import com.medvault.dto.PatientProfileRequest;
import com.medvault.dto.ProfessionalProfileRequest;
import com.medvault.dto.UserDto;
import com.medvault.dto.UserResponse;
import com.medvault.exception.ResourceNotFoundException;
import com.medvault.model.PatientProfile;
import com.medvault.model.ProfessionalProfile;
import com.medvault.model.Role;
import com.medvault.model.User;
import com.medvault.repository.PatientProfileRepository;
import com.medvault.repository.ProfessionalProfileRepository;
import com.medvault.repository.UserRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PatientProfileRepository patientProfileRepository;
    @Autowired
    private ProfessionalProfileRepository professionalProfileRepository;

    public List<PatientProfileDto> getAllPatientDetails() {
        return patientProfileRepository.findAll().stream()
                .map(this::mapToPatientProfileDto) // Calls the single, corrected helper method
                .collect(Collectors.toList());
    }
    
    public UserResponse getCurrentUser(String username) {
        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new RuntimeException("User not found for email: " + username));
        return mapToUserResponse(user);
    }

    @Transactional
    public UserResponse createOrUpdatePatientProfile(String username, PatientProfileRequest request) {
        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new RuntimeException("User not found for email: " + username));
        
        PatientProfile profile = patientProfileRepository.findByUser(user)
                .orElse(new PatientProfile());
        
        profile.setUser(user);
        profile.setDateOfBirth(request.getDateOfBirth());
        profile.setGender(request.getGender());
        profile.setBloodGroup(request.getBloodGroup());
        profile.setMedicalConditions(request.getMedicalConditions());
        profile.setCurrentMedications(request.getCurrentMedications());
        profile.setEmergencyContactName(request.getEmergencyContactName());
        profile.setEmergencyContactPhone(request.getEmergencyContactPhone());
        
        if (request.getPhoneNumber() != null && !request.getPhoneNumber().trim().isEmpty()) {
            profile.setPhoneNumber(request.getPhoneNumber());
        } else {
            profile.setPhoneNumber(user.getPhoneNumber());
        }
        
        patientProfileRepository.save(profile);
        return mapToUserResponse(user);
    }
    
    @Transactional
    public UserResponse createProfessionalProfile(String username, ProfessionalProfileRequest request) {
        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new RuntimeException("User not found for email: " + username));
        
        if (professionalProfileRepository.findByUser(user).isPresent()) {
            throw new IllegalStateException("A professional profile already exists for this user.");
        }
        
        ProfessionalProfile profile = new ProfessionalProfile();
        profile.setUser(user);
        profile.setLicenseNumber(request.getLicenseNumber());
        profile.setSpecialization(request.getSpecialization());
        // ... set other professional profile fields ...
        
        professionalProfileRepository.save(profile);
        return mapToUserResponse(user);
    }
    
    @Transactional(readOnly = true)
    public Optional<PatientProfileDto> getPatientProfileByUserId(Long userId) {
        return patientProfileRepository.findByUserId(userId)
                .map(this::mapToPatientProfileDto); // Calls the single, corrected helper method
    }

    // --- HELPER METHODS ---

    /**
     * ✅ CONSOLIDATED AND FIXED HELPER METHOD
     * This is now the single source of truth for converting a PatientProfile entity to a DTO.
     * It safely handles null values for gender or other optional fields.
     */
    private PatientProfileDto mapToPatientProfileDto(PatientProfile profile) {
        if (profile == null) {
            return null;
        }

        User user = profile.getUser();
        if (user == null) {
            // This case indicates a data integrity issue but is handled safely.
            return null; 
        }

        // Create the nested UserDto
        UserDto userDto = new UserDto();
        userDto.setName(user.getFirstName() + " " + user.getLastName());
        userDto.setEmail(user.getEmail());

        // Create the main PatientProfileDto
        PatientProfileDto dto = new PatientProfileDto();
        dto.setId(profile.getId());
        dto.setPhoneNumber(profile.getPhoneNumber());
        dto.setDateOfBirth(profile.getDateOfBirth());
        
        // THE FIX: Check if gender is null before calling .name()
        if (profile.getGender() != null) {
            dto.setGender(profile.getGender().name());
        } else {
            dto.setGender(null); // Explicitly set to null if not present
        }
        
        dto.setBloodGroup(profile.getBloodGroup());
        dto.setMedicalConditions(profile.getMedicalConditions());
        dto.setCurrentMedications(profile.getCurrentMedications());
        dto.setEmergencyContactName(profile.getEmergencyContactName());
        dto.setEmergencyContactPhone(profile.getEmergencyContactPhone());
        dto.setUser(userDto);
        
        return dto;
    }
    @Transactional(readOnly = true)
    public UserResponse getUserDetailsById(Long userId) {
        // Use the new repository method that eagerly fetches roles
        User user = userRepository.findByIdWithRoles(userId) 
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));
                
        // This will now work perfectly because the roles are already loaded.
        return mapToUserResponse(user); 
    }
    private UserResponse mapToUserResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setFirstName(user.getFirstName());
        response.setLastName(user.getLastName());
        response.setPhoneNumber(user.getPhoneNumber());
        response.setCreatedAt(user.getCreatedAt());

        Set<String> roleNames = user.getRoles().stream()
                .map(role -> role.getName().name())
                .collect(Collectors.toSet());
        response.setRoles(roleNames);

        return response;
    }
}
package com.medvault.controller;

import com.medvault.dto.PatientProfileDto;
import com.medvault.dto.PatientProfileRequest;
import com.medvault.dto.ProfessionalProfileRequest;
import com.medvault.dto.UserDto;
import com.medvault.dto.UserResponse;
import com.medvault.exception.ResourceNotFoundException;
import com.medvault.model.PatientProfile;
import com.medvault.model.User;
import com.medvault.repository.UserRepository;

import com.medvault.security.UserPrincipal;
import com.medvault.service.UserService;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    @Autowired
    private  UserService userService;
    @Autowired
    private UserRepository userRepository;
    @GetMapping("/me")
    // Change the return type from User to UserResponse
    public ResponseEntity<UserResponse> getCurrentUser(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        
        // Call the new, safe service method that returns the DTO
        UserResponse userResponse = userService.getUserDetailsById(userPrincipal.getId());

        // This is now 100% safe and will not cause a LazyInitializationException
        return ResponseEntity.ok(userResponse);
    }
//    @GetMapping("/me")
//    public ResponseEntity<User> getCurrentUser(@AuthenticationPrincipal UserPrincipal userPrincipal) {
//        // Because of @AuthenticationPrincipal, userPrincipal is now correctly injected
//        // and will never be null if the token is valid.
//        
//        // We use the ID from the principal to fetch the full, fresh user details from the database
//        User user = userRepository.findById(userPrincipal.getId())
//                .orElseThrow(() -> new RuntimeException("Authenticated user not found in database"));
//
//        // It's good practice to return a DTO here instead of the full entity,
//        // but for now, this will work perfectly.
//        return ResponseEntity.ok(user);
//    }
//    @GetMapping("/me/patient-profile")
//    @PreAuthorize("hasRole('PATIENT')")
//    public ResponseEntity<PatientProfileDto> getCurrentPatientProfile() {
//        // The service now returns an Optional. The controller handles what to do with it.
//        return userService.getAuthenticatedPatientProfile()
//                .map(ResponseEntity::ok) // If the Optional contains a profile, wrap it in a 200 OK response.
//                .orElse(ResponseEntity.notFound().build()); // If the Optional is empty, build a 404 Not Found response.
//    }
 // In UserController.java (This is the corrected code)

//   // In your UserController.java

//
//    @GetMapping("/me/patient-profile")
//    @PreAuthorize("hasRole('PATIENT')")
//    public ResponseEntity<PatientProfileDto> getCurrentPatientProfile() {
//        // This is the critical change
//        PatientProfileDto profile = userService.getAuthenticatedPatientProfile()
//                .orElseThrow(() -> new ResourceNotFoundException("Patient profile has not been created for the current user."));
//
//        return ResponseEntity.ok(profile);
//    }
    
    
    @GetMapping("/me/patient-profile")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<PatientProfileDto> getCurrentPatientProfile(
            @AuthenticationPrincipal UserPrincipal userPrincipal) { // <-- CHANGE #1: Get the authenticated user directly

        // This is the most important change. We now call the new, reliable service method
        // and pass it the user's ID, which we know is correct.
        PatientProfileDto profile = userService.getPatientProfileByUserId(userPrincipal.getId()) // <-- CHANGE #2: Call the correct service method
                .orElseThrow(() -> new ResourceNotFoundException("Patient profile has not been created for the current user."));

        return ResponseEntity.ok(profile);
    }
    @PostMapping("/profile/patient")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<UserResponse> createPatientProfile(
            @AuthenticationPrincipal UserPrincipal userDetails,
            @RequestBody PatientProfileRequest request) {
        // Change this line
        UserResponse response = userService.createOrUpdatePatientProfile(userDetails.getUsername(), request);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/profile/professional")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<UserResponse> createProfessionalProfile(
            @AuthenticationPrincipal UserPrincipal userDetails,
            @RequestBody ProfessionalProfileRequest request) {
        UserResponse response = userService.createProfessionalProfile(userDetails.getUsername(), request);
        return ResponseEntity.ok(response);
    }
}
package com.medvault.controller;

import com.medvault.dto.DoctorResponseDto;
import com.medvault.dto.PatientProfileDto;
import com.medvault.security.UserPrincipal;
import com.medvault.service.DoctorService;
import lombok.RequiredArgsConstructor; // ✅ ADD THIS IMPORT
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/doctors")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor // ✅ ADD THIS ANNOTATION
public class DoctorController {

    // ✅ FIX: Use constructor injection for consistency and best practices.
    private final DoctorService doctorService;

    @GetMapping
    public ResponseEntity<List<DoctorResponseDto>> getAllDoctors() {
        List<DoctorResponseDto> doctors = doctorService.getAllDoctors();
        return ResponseEntity.ok(doctors);
    }

    @GetMapping("/patients")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<List<PatientProfileDto>> getMyPatients(@AuthenticationPrincipal UserPrincipal currentUser) {
        List<PatientProfileDto> patients = doctorService.getMyPatients(currentUser.getId());
        return ResponseEntity.ok(patients);
    }
}
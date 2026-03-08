// File: src/main/java/com/medvault/controller/AppointmentController.java

package com.medvault.controller;

import com.medvault.dto.AppointmentRequestDto;
import com.medvault.dto.AppointmentResponseDto;
import com.medvault.dto.NewAppointmentRequestDto;
import com.medvault.exception.ResourceNotFoundException;
import com.medvault.model.Appointment;
import com.medvault.model.AppointmentStatus;
import com.medvault.model.PatientProfile;
import com.medvault.repository.PatientProfileRepository;
import com.medvault.security.UserPrincipal;
import com.medvault.service.AppointmentService;
import com.medvault.service.PermissionService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor // Use constructor injection for consistency
@CrossOrigin(origins = "*")
public class AppointmentController {
   @Autowired
    private  AppointmentService appointmentService; 
   private final PatientProfileRepository patientProfileRepository;
   private final PermissionService permissionService;// Correct dependency injection
// In src/main/java/com/medvault/controller/AppointmentController.java
// In: src/main/java/com/medvault/controller/AppointmentController.java

// ⬇️ REPLACE YOUR CURRENT getAppointmentsForPatient METHOD WITH THIS ONE ⬇️
// In: src/main/java/com/medvault/controller/AppointmentController.java

// ⬇️ REPLACE YOUR CURRENT getAppointmentsForPatient METHOD WITH THIS ONE ⬇️
   @GetMapping("/patient/{patientProfileId}")
   @PreAuthorize("hasRole('DOCTOR')")
   public ResponseEntity<List<AppointmentResponseDto>> getAppointmentsForPatient( // <-- FIX 1: Return type is now DTO
           @PathVariable Long patientProfileId,
           @AuthenticationPrincipal UserPrincipal doctor) {
       
       // The security check is still perfect.
       PatientProfile patientProfile = patientProfileRepository.findById(patientProfileId)
               .orElseThrow(() -> new ResourceNotFoundException("Patient profile not found with ID: " + patientProfileId));
       Long patientUserId = patientProfile.getUser().getId();
       if (!permissionService.hasAccess(doctor.getId(), patientUserId)) {
           throw new AccessDeniedException("You do not have permission to view this patient's appointments.");
       }
       
       // ✅ FIX 2: This now correctly receives a list of DTOs from the service
       List<AppointmentResponseDto> appointments = appointmentService.getAppointmentsForPatient(patientProfileId);
       return ResponseEntity.ok(appointments);
   }
   @PutMapping("/{appointmentId}/cancel-by-patient") // <-- More descriptive and unique URL
   @PreAuthorize("hasRole('PATIENT')")
   public ResponseEntity<Void> cancelAppointmentByPatient( // <-- Also good practice to rename the method
           @PathVariable Long appointmentId,
           @AuthenticationPrincipal UserPrincipal patient) {
       
       appointmentService.cancelAppointmentByPatient(appointmentId, patient.getId());
       return ResponseEntity.ok().build();
   }
    @GetMapping("/{appointmentId}")
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR', 'ADMIN')")
    public ResponseEntity<AppointmentResponseDto> getAppointmentById(
            @PathVariable Long appointmentId,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {

        return ResponseEntity.ok(appointmentService.getAppointmentById(appointmentId, userPrincipal));
    }
    
    // --- 🩺 DOCTOR ENDPOINTS ---

    @GetMapping("/doctor/me")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<List<AppointmentResponseDto>> getMyDoctorAppointments(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        return ResponseEntity.ok(appointmentService.getDoctorAppointments(userPrincipal.getId()));
    }

    @GetMapping("/doctor/requests")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<List<AppointmentResponseDto>> getDoctorPendingRequests(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        return ResponseEntity.ok(appointmentService.getDoctorPendingRequests(userPrincipal.getId()));
    }

    @PutMapping("/{appointmentId}/approve")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<AppointmentResponseDto> approveAppointmentByDoctor(
            @PathVariable Long appointmentId,
            @RequestParam(required = false) String doctorNotes,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {

        AppointmentResponseDto response = appointmentService.updateAppointmentStatusDoctor(
                appointmentId, userPrincipal.getId(), "APPROVED", doctorNotes); // Note: "APPROVE" matches service logic
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{appointmentId}/reject")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<AppointmentResponseDto> rejectAppointmentByDoctor(
            @PathVariable Long appointmentId,
            @RequestParam(required = false) String reason,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {

        // FIX: Changed "REJECTD" to "REJECTED"
        AppointmentResponseDto response = appointmentService.updateAppointmentStatusDoctor(
                appointmentId, userPrincipal.getId(), "REJECTED", reason); 
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{appointmentId}/complete")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<AppointmentResponseDto> completeAppointmentByDoctor(
            @PathVariable Long appointmentId,
            @RequestParam(required = false) String doctorNotes,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {

        return ResponseEntity.ok(appointmentService.completeAppointment(appointmentId, userPrincipal.getId(), doctorNotes));
    }

    @GetMapping("/doctor/dashboard")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<Map<String, Long>> getDoctorDashboardStats(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {

        Long doctorId = userPrincipal.getId();
        long total = appointmentService.countAppointmentsByDoctor(doctorId);
        long completed = appointmentService.countAppointmentsByDoctorAndStatus(doctorId, AppointmentStatus.COMPLETED);
        long approved = appointmentService.countAppointmentsByDoctorAndStatus(doctorId, AppointmentStatus.APPROVED);

        Map<String, Long> stats = new HashMap<>();
        stats.put("totalAppointments", total);
        stats.put("completedAppointments", completed);
        stats.put("approvedAppointments", approved);

        return ResponseEntity.ok(stats);
    }

    // --- 👤 PATIENT ENDPOINTS ---
 // --- 👤 PATIENT ENDPOINTS ---

    @PostMapping("/book") // ✅ This is the NEW, CORRECT endpoint
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<AppointmentResponseDto> bookAppointment(
            @Valid @RequestBody NewAppointmentRequestDto newAppointmentRequest,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        
        AppointmentResponseDto newAppointment = appointmentService.bookNewAppointment(
            newAppointmentRequest, 
            userPrincipal.getId()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(newAppointment);
    }

    

    @GetMapping("/patient/me")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<List<AppointmentResponseDto>> getMyPatientAppointments(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {

        return ResponseEntity.ok(appointmentService.getPatientAppointments(userPrincipal.getId()));
    }
  
    @PutMapping("/{appointmentId}/cancel")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<String> cancelAppointment(
            @PathVariable Long appointmentId,
            @RequestParam(required = false) String reason,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {

        appointmentService.cancelAppointmentByPatient(appointmentId, userPrincipal.getId(), reason);
        return ResponseEntity.ok("Appointment cancelled successfully.");
    }

    // --- 🧑‍💼 ADMIN ENDPOINTS ---

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<AppointmentResponseDto>> getAllAppointments() {
        return ResponseEntity.ok(appointmentService.getAllAppointments());
    }

    @GetMapping("/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<AppointmentResponseDto>> getPendingAppointments() {
        return ResponseEntity.ok(appointmentService.getPendingAppointments());
    }

    @PutMapping("/{appointmentId}/approve/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AppointmentResponseDto> adminApproveAppointment(@PathVariable Long appointmentId) {
        return ResponseEntity.ok(appointmentService.adminApproveAppointment(appointmentId));
    }

    @PutMapping("/{appointmentId}/reject/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AppointmentResponseDto> adminRejectAppointment(
            @PathVariable Long appointmentId,
            @RequestParam(required = false) String reason) {

        return ResponseEntity.ok(appointmentService.adminRejectAppointment(appointmentId, reason));
    }
}
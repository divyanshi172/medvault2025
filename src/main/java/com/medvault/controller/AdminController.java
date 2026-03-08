package com.medvault.controller;

import com.medvault.dto.AdminStatsDto;
import com.medvault.dto.AppointmentResponseDto;
import com.medvault.dto.DoctorResponseDto;
import com.medvault.dto.PatientProfileDto;
import com.medvault.model.ProfessionalProfile;
import com.medvault.service.AdminService;
import com.medvault.service.AppointmentService;
import com.medvault.service.EmailService;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class AdminController {

    private final AdminService adminService;
    private final AppointmentService appointmentService;
    private final EmailService emailService;

    // --- Invitation ---
    @PostMapping("/invite-doctor")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> inviteDoctor(@RequestParam String email) {
        try {
            if (email == null || email.isEmpty()) {
                return ResponseEntity.badRequest().body("Email is required");
            }
            String link = "http://localhost:5173/doctor-register?email=" + email;
            emailService.sendDoctorInvitation(email, link);
            return ResponseEntity.ok("Invitation sent successfully to " + email);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error sending email: " + e.getMessage());
        }
    }
   
    // --- Dashboard ---
    @GetMapping("/dashboard/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AdminStatsDto> getDashboardStats() {
        return ResponseEntity.ok(adminService.getAdminStats());
    }

    // --- Doctor Management ---
    @GetMapping("/doctors")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<DoctorResponseDto>> getAllDoctors() {
        return ResponseEntity.ok(adminService.getAllDoctors());
    }

    @GetMapping("/doctors/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ProfessionalProfile>> getPendingDoctors() {
        // Updated to match the method name in AdminService
        return ResponseEntity.ok(adminService.getPendingVerificationDoctors());
    }

    /**
     * ✅ FIXED: Now calls verifyDoctorDocuments which handles the User ID lookup correctly
     */
    @PostMapping("/doctors/{doctorId}/verify")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> verifyDoctor(
            @PathVariable Long doctorId, 
            @RequestParam String status) {
        
        try {
            if ("APPROVED".equalsIgnoreCase(status)) {
                // Call the unified verification logic
                adminService.verifyDoctorDocuments(doctorId, "APPROVED", null);
                return ResponseEntity.ok("Doctor approved successfully.");
            } 
            else if ("REJECTED".equalsIgnoreCase(status)) {
                // Call the unified verification logic
                adminService.verifyDoctorDocuments(doctorId, "REJECTED", "Admin Rejection");
                return ResponseEntity.ok("Doctor rejected.");
            } 
            else {
                return ResponseEntity.badRequest().body("Invalid status. Use 'APPROVED' or 'REJECTED'.");
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error updating status: " + e.getMessage());
        }
    }

    // --- Patient Management ---
    @GetMapping("/patients")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<PatientProfileDto>> getAllPatients() {
        return ResponseEntity.ok(adminService.getAllPatients());
    }

    @DeleteMapping("/patients/{id}/remove")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> removePatient(@PathVariable Long id) {
        adminService.removePatient(id);
        return ResponseEntity.noContent().build(); 
    }

    // --- Appointment Management ---
    @GetMapping("/appointments/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<AppointmentResponseDto>> getPendingAppointments() {
        return ResponseEntity.ok(appointmentService.getPendingAppointments());
    }

    @PutMapping("/appointments/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AppointmentResponseDto> approveAppointment(@PathVariable Long id) {
        return ResponseEntity.ok(appointmentService.adminApproveAppointment(id));
    }

    @PutMapping("/appointments/{id}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AppointmentResponseDto> rejectAppointment(
            @PathVariable Long id,
            @RequestParam(required = false) String reason) {
        return ResponseEntity.ok(appointmentService.adminRejectAppointment(id, reason));
    }
}
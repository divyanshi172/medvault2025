// File: src/main/java/com/medvault/service/AppointmentService.java

package com.medvault.service;

import com.medvault.dto.NewAppointmentRequestDto;
import com.medvault.dto.AppointmentResponseDto;
import com.medvault.exception.AppointmentConflictException;
import com.medvault.exception.ResourceNotFoundException;
import com.medvault.mapper.AppointmentMapper;
import com.medvault.model.*;
import com.medvault.repository.AppointmentRepository;
import com.medvault.repository.DoctorScheduleRepository;
import com.medvault.repository.UserRepository;
import com.medvault.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import com.medvault.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import com.medvault.repository.AccessPermissionRepository;
import com.medvault.repository.PatientProfileRepository;

@Service
@RequiredArgsConstructor 
public class AppointmentService {

    // --- DEPENDENCIES ---
	@Autowired
    private  AppointmentRepository appointmentRepository;
	@Autowired
    private  UserRepository userRepository;
    @Autowired
    private  DoctorScheduleRepository scheduleRepository;
    @Autowired
    private  AppointmentMapper appointmentMapper;
    @Autowired
    private AccessPermissionRepository accessPermissionRepository;
    @Autowired
    private PatientProfileRepository patientProfileRepository;
    @Autowired
    private EmailService emailService;
    // ... bookNewAppointment and other methods remain unchanged ...
//    @Transactional
//    public AppointmentResponseDto bookNewAppointment(NewAppointmentRequestDto request, Long patientId) {
//        User patient = userRepository.findById(patientId)
//                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id: " + patientId));
//        
//        User doctor = userRepository.findById(request.getDoctorId())
//                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: ".concat(request.getDoctorId().toString())));
//
//        LocalDateTime appointmentDateTime = LocalDateTime.of(request.getAppointmentDate(), request.getAppointmentTime());
//
//        if (appointmentDateTime.isBefore(LocalDateTime.now())) {
//            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot book an appointment in the past.");
//        }
//        
//        if (appointmentRepository.existsByDoctorAndAppointmentDateTime(doctor, appointmentDateTime)) {
//            throw new AppointmentConflictException("This time slot is no longer available.");
//        }
//        
//        Appointment newAppointment = new Appointment();
//        newAppointment.setPatient(patient);
//        newAppointment.setDoctor(doctor);
//        newAppointment.setAppointmentDateTime(appointmentDateTime);
//        newAppointment.setReason(request.getReason());
//        newAppointment.setPatientNotes(request.getNotes());
//        newAppointment.setStatus(AppointmentStatus.PENDING);
//        
//        Appointment savedAppointment = appointmentRepository.save(newAppointment);
//        
//        return mapAppointmentToDtoWithUsers(savedAppointment);
//    }
    @Transactional
    public AppointmentResponseDto bookNewAppointment(NewAppointmentRequestDto request, Long patientId) {
        
        // ✅ STEP 1: Define 'patient' variable
        User patient = userRepository.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id: " + patientId));
        
        // ✅ STEP 2: Define 'doctor' variable
        User doctor = userRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + request.getDoctorId()));

        // ✅ STEP 3: Time Logic
        LocalDateTime appointmentDateTime = LocalDateTime.of(request.getAppointmentDate(), request.getAppointmentTime());

        if (appointmentDateTime.isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot book an appointment in the past.");
        }
        
        if (appointmentRepository.existsByDoctorAndAppointmentDateTime(doctor, appointmentDateTime)) {
            throw new AppointmentConflictException("This time slot is no longer available.");
        }
        
        // ✅ STEP 4: Create Appointment using variables from Step 1 & 2
        Appointment newAppointment = new Appointment();
        newAppointment.setPatient(patient); // Error is gone now because 'patient' is defined above
        newAppointment.setDoctor(doctor);   // Error is gone now because 'doctor' is defined above
        
        newAppointment.setAppointmentDateTime(appointmentDateTime);
        
        // The Fix for "start_time cannot be null"
        newAppointment.setStartTime(appointmentDateTime); 
        
        newAppointment.setReason(request.getReason());
        newAppointment.setPatientNotes(request.getNotes());
        newAppointment.setStatus(AppointmentStatus.PENDING);
        
        Appointment savedAppointment = appointmentRepository.save(newAppointment);
        
        return mapAppointmentToDtoWithUsers(savedAppointment);
    }
    // ⬇️ THIS IS THE METHOD WE ARE FIXING ⬇️
    @Transactional(readOnly = true)
    public List<AppointmentResponseDto> getAppointmentsForPatient(Long patientProfileId) {
        
        // ✅ THE FINAL FIX ✅
        // Step 1: Use the patientProfileId to find the actual PatientProfile.
        PatientProfile patientProfile = patientProfileRepository.findById(patientProfileId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient profile not found with ID: " + patientProfileId));

        // Step 2: Get the corresponding User ID from the profile.
        Long patientUserId = patientProfile.getUser().getId();

        // Step 3: Now, use the correct USER ID to find the appointments.
        List<Appointment> appointments = appointmentRepository.findByPatientIdWithDetails(patientUserId);
        
        // Step 4: Map to DTOs as before.
        return appointments.stream()
                .map(this::mapAppointmentToDtoWithUsers)
                .collect(Collectors.toList());
    }

    // ... All other methods from here on remain the same ...
    @Transactional
    public AppointmentResponseDto updateAppointmentStatusDoctor(Long appointmentId, Long doctorId, String action, String reason) {
        Appointment appointment = appointmentRepository.findByIdWithDetails(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id: " + appointmentId));

        if (!appointment.getDoctor().getId().equals(doctorId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Unauthorized");
        }
        if (appointment.getStatus() != AppointmentStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only pending appointments can be modified.");
        }
        
        // logic to set status
        if ("APPROVED".equalsIgnoreCase(action)) {
            appointment.setStatus(AppointmentStatus.APPROVED);
            appointment.setApprovedAt(LocalDateTime.now());

            // ... your existing permission/profile logic ...
            AccessPermission permission = new AccessPermission();
            permission.setDoctor(appointment.getDoctor());
            permission.setPatient(appointment.getPatient());
            permission.setStatus(PermissionStatus.APPROVED);
            permission.setActionTimestamp(LocalDateTime.now());
            accessPermissionRepository.save(permission);

            User patient = appointment.getPatient();
            if (patient.getPatientProfile() == null) {
                PatientProfile newProfile = new PatientProfile();
                newProfile.setUser(patient);
                newProfile.setCreatedAt(LocalDateTime.now());
                newProfile.setUpdatedAt(LocalDateTime.now());
                patientProfileRepository.save(newProfile);
            }

        } else if ("REJECTED".equalsIgnoreCase(action)) {
            appointment.setStatus(AppointmentStatus.REJECTED);
            appointment.setRejectionReason(reason);
            appointment.setRejectedAt(LocalDateTime.now());
        } else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid action.");
        }
        
        Appointment savedAppointment = appointmentRepository.save(appointment);

        // 2. TRIGGER EMAIL SENDING HERE (AFTER SAVE)
        // We assume User entity has a getEmail() method. 
        // If your User entity uses username as email, use getUsername()
        try {
            if (savedAppointment.getPatient() != null && savedAppointment.getPatient().getEmail() != null) {
                
                // We use your custom .getName() method here for a better greeting
                String patientName = savedAppointment.getPatient().getName();
                String doctorName = savedAppointment.getDoctor().getName();
                String patientEmail = savedAppointment.getPatient().getEmail();
                String dateStr = savedAppointment.getAppointmentDateTime().toString();

                emailService.sendAppointmentNotification(
                    patientEmail,
                    patientName,
                    doctorName,
                    dateStr,
                    action.toUpperCase(), // "APPROVED" or "REJECTED"
                    reason
                );
            }
        } catch (Exception e) {
            // Log the error but don't fail the transaction if email fails
            System.err.println("Could not send email to " + savedAppointment.getPatient().getEmail() + ": " + e.getMessage());
        }

        return mapAppointmentToDtoWithUsers(savedAppointment);
    }

    // (Include all your other existing methods like getDoctorAppointments, completeAppointment, etc., here)
    public List<DoctorSchedule> getAvailableSlots(Long doctorId, LocalDate date) {
        List<DoctorSchedule> allSlotsForDay = scheduleRepository.findByDoctorIdAndDate(doctorId, date);
        if (allSlotsForDay.isEmpty()) {
            return List.of();
        }

        List<Appointment> bookedAppointments = appointmentRepository.findByDoctor_IdAndAppointmentDateTimeBetween(
                doctorId, date.atStartOfDay(), date.atTime(23, 59, 59));

        Set<Long> bookedScheduleIds = bookedAppointments.stream()
                .filter(appointment -> appointment.getScheduleId() != null)
                .map(Appointment::getScheduleId)
                .collect(Collectors.toSet());

        return allSlotsForDay.stream()
                .filter(slot -> !bookedScheduleIds.contains(slot.getId()))
                .filter(slot -> LocalDateTime.of(slot.getDate(), slot.getStartTime()).isAfter(LocalDateTime.now()))
                .collect(Collectors.toList());
    }

    public AppointmentResponseDto getAppointmentById(Long appointmentId, UserPrincipal userPrincipal) {
         Appointment appointment = appointmentRepository.findByIdWithDetails(appointmentId)
                 .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id: " + appointmentId));

         Long userId = userPrincipal.getId();
         boolean isAdmin = userPrincipal.getAuthorities().stream()
                 .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));

         if (isAdmin || appointment.getPatient().getId().equals(userId) || appointment.getDoctor().getId().equals(userId)) {
             return mapAppointmentToDtoWithUsers(appointment);
         } else {
             throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not authorized to view this appointment.");
         }
     }

    public List<AppointmentResponseDto> getDoctorAppointments(Long doctorId) {
        return appointmentRepository.findByDoctorIdWithDetails(doctorId).stream()
                .map(this::mapAppointmentToDtoWithUsers)
                .collect(Collectors.toList());
    }

    public List<AppointmentResponseDto> getDoctorPendingRequests(Long doctorId) {
        List<Appointment> appointments = appointmentRepository.findDoctorAppointmentsByStatusWithDetails(doctorId, AppointmentStatus.PENDING);
        return appointments.stream()
                .map(this::mapAppointmentToDtoWithUsers)
                .collect(Collectors.toList());
    }

    public List<AppointmentResponseDto> getDoctorApprovedAppointments(Long doctorId) {
        List<Appointment> appointments = appointmentRepository.findDoctorAppointmentsByStatusWithDetails(doctorId, AppointmentStatus.APPROVED);
        return appointments.stream()
                .map(this::mapAppointmentToDtoWithUsers)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public void cancelAppointmentByPatient(Long appointmentId, Long patientId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));

        if (!appointment.getPatient().getId().equals(patientId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not authorized to cancel this appointment.");
        }

        if (appointment.getStatus() != AppointmentStatus.PENDING && appointment.getStatus() != AppointmentStatus.APPROVED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only pending or approved appointments can be cancelled.");
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointment.setCancelledAt(LocalDateTime.now());
        appointmentRepository.save(appointment);
    }
    
    @Transactional
    public AppointmentResponseDto completeAppointment(Long appointmentId, Long doctorId, String doctorNotes) {
        Appointment appointment = appointmentRepository.findByIdWithDetails(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id: " + appointmentId));

        if (!appointment.getDoctor().getId().equals(doctorId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Unauthorized");
        }
        if (appointment.getStatus() != AppointmentStatus.APPROVED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only approved appointments can be completed.");
        }
        appointment.setStatus(AppointmentStatus.COMPLETED);
        appointment.setDoctorNotes(doctorNotes);
        appointment.setCompletedAt(LocalDateTime.now());
        
        Appointment savedAppointment = appointmentRepository.save(appointment);
        return mapAppointmentToDtoWithUsers(savedAppointment);
    }
    
    @Transactional
    public AppointmentResponseDto adminApproveAppointment(Long appointmentId) {
        Appointment appointment = appointmentRepository.findByIdWithDetails(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id: " + appointmentId));
        if (appointment.getStatus() != AppointmentStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only pending appointments can be approved");
        }
        appointment.setStatus(AppointmentStatus.APPROVED);
        appointment.setApprovedAt(LocalDateTime.now());
        
        Appointment savedAppointment = appointmentRepository.save(appointment);
        return mapAppointmentToDtoWithUsers(savedAppointment);
    }

    @Transactional
    public AppointmentResponseDto adminRejectAppointment(Long appointmentId, String reason) {
        Appointment appointment = appointmentRepository.findByIdWithDetails(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id: " + appointmentId));
        if (appointment.getStatus() != AppointmentStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only pending appointments can be rejected");
        }
        appointment.setStatus(AppointmentStatus.REJECTED);
        appointment.setRejectionReason(reason != null ? reason : "Rejected by admin");
        appointment.setRejectedAt(LocalDateTime.now());
        
        Appointment savedAppointment = appointmentRepository.save(appointment);
        return mapAppointmentToDtoWithUsers(savedAppointment);
    }

    public List<AppointmentResponseDto> getAllAppointments() {
        return appointmentRepository.findAllWithDetails().stream()
                .map(this::mapAppointmentToDtoWithUsers)
                .collect(Collectors.toList());
    }

    public List<AppointmentResponseDto> getPendingAppointments() {
        return appointmentRepository.findByStatusWithDetails(AppointmentStatus.PENDING).stream()
                .map(this::mapAppointmentToDtoWithUsers)
                .collect(Collectors.toList());
    }

    @Transactional
    public void cancelAppointmentByPatient(Long appointmentId, Long patientId, String reason) {
        Appointment appointment = appointmentRepository.findByIdAndPatient_Id(appointmentId, patientId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Appointment not found or unauthorized"));
        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointment.setReason(reason != null ? reason : "Cancelled by patient");
        appointment.setCancelledAt(LocalDateTime.now());
        appointmentRepository.save(appointment);
    }

    public List<AppointmentResponseDto> getPatientAppointments(Long patientId) {
        return appointmentRepository.findByPatientIdWithDetails(patientId).stream()
                .map(this::mapAppointmentToDtoWithUsers)
                .collect(Collectors.toList());
    }


    public long countAppointmentsByDoctor(Long doctorId) {
        return appointmentRepository.countByDoctor_Id(doctorId);
    }

    public long countAppointmentsByDoctorAndStatus(Long doctorId, AppointmentStatus status) {
        return appointmentRepository.countByDoctor_IdAndStatus(doctorId, status);
    }

    private AppointmentResponseDto mapAppointmentToDtoWithUsers(Appointment appointment) {
        User patient = appointment.getPatient();
        User doctor = appointment.getDoctor();
        return appointmentMapper.toResponseDto(appointment, patient, doctor);
    }
}
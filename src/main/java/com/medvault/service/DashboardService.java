// File: src/main/java/com/medvault/service/DashboardService.java

package com.medvault.service;

import com.medvault.dto.AppointmentSummaryDto;
import com.medvault.dto.DashboardDto;
import com.medvault.dto.HealthSummaryDto;
import com.medvault.model.Appointment;
import com.medvault.model.PatientProfile;
import com.medvault.model.User;
import com.medvault.repository.AppointmentRepository;
import com.medvault.repository.PatientProfileRepository;
import com.medvault.repository.PatientDocumentRepository;
import com.medvault.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; // ✅ 1. ADD THIS IMPORT

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final UserRepository userRepository;
    private final PatientProfileRepository profileRepository;
    private final AppointmentRepository appointmentRepository;
    private final PatientDocumentRepository documentRepository;
    
    /**
     * ✅ 2. ADD THIS ANNOTATION
     * This tells Spring to wrap this method in a database transaction,
     * keeping the session open until the method returns.
     * `readOnly = true` is a performance optimization for GET operations.
     */
    @Transactional(readOnly = true)
    public DashboardDto getDashboardData(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
        
        DashboardDto dashboardDto = new DashboardDto();
        dashboardDto.setPatientName(user.getName());

        // Get Upcoming Appointment
        Optional<Appointment> nextAppointmentOpt = appointmentRepository
            .findFirstByPatientIdAndStartTimeAfterOrderByStartTimeAsc(userId, LocalDateTime.now());
        
        // This part will now work because the session is still open
        nextAppointmentOpt.ifPresent(app -> {
            dashboardDto.setUpcomingAppointment(new AppointmentSummaryDto(
                app.getId(),
                app.getStartTime(),
                app.getDoctor().getName(),    // <-- This can now successfully load the doctor
                app.getDoctor().getSpecialty() // <-- This can now successfully load the specialty
            ));
        });

        // Get Health Summary
        Optional<PatientProfile> profileOpt = profileRepository.findByUserId(userId);
        profileOpt.ifPresent(profile -> {
            dashboardDto.setHealthSummary(new HealthSummaryDto(
                profile.getBloodGroup(),
                profile.getAllergies(),
                profile.getMedicalConditions()
            ));
        });

        // Get Notification Counts
        dashboardDto.setNewDocumentsCount(documentRepository.countByPatientId(userId));
        dashboardDto.setUnreadMessagesCount(0); // Placeholder

        return dashboardDto;
    }
}
// File: src/main/java/com/medvault/mapper/AppointmentMapper.java
package com.medvault.mapper;

import com.medvault.dto.AppointmentResponseDto;
import com.medvault.model.Appointment;
import com.medvault.model.ProfessionalProfile;
import com.medvault.model.User;
import com.medvault.repository.ReviewRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class AppointmentMapper {
	@Autowired
	private ReviewRepository reviewRepository;

    // --- CORRECTION #1: The method now accepts all the data it needs to build the DTO. ---
    public AppointmentResponseDto toResponseDto(Appointment appointment, User patient, User doctor) {
        if (appointment == null) {
            return null;
        }

        AppointmentResponseDto dto = new AppointmentResponseDto();

        // Map details from the Appointment entity
        dto.setId(appointment.getId());
        dto.setAppointmentDateTime(appointment.getAppointmentDateTime());
        dto.setAppointmentDate(appointment.getAppointmentDate());
        dto.setEndTime(appointment.getEndTime());
        dto.setStatus(appointment.getStatus());
        dto.setReason(appointment.getReason());
        dto.setPatientNotes(appointment.getPatientNotes());
        dto.setDoctorNotes(appointment.getDoctorNotes());
        dto.setRejectionReason(appointment.getRejectionReason());
        dto.setCreatedAt(appointment.getCreatedAt());

        // Map details from the Patient User entity
        if (patient != null) {
            dto.setPatientId(patient.getId());
            dto.setPatientName(patient.getUsername()); // Or getFirstName() + getLastName()
        }

        // Map details from the Doctor User entity
        if (doctor != null) {
            dto.setDoctorId(doctor.getId());
            dto.setDoctorName(doctor.getUsername()); // Or getFirstName() + getLastName()
            
            // Safely get the specialization from the doctor's profile
            ProfessionalProfile profile = doctor.getProfessionalProfile();
            if (profile != null) {
                dto.setDoctorSpecialization(profile.getSpecialization());
            } else {
                dto.setDoctorSpecialization("N/A");
            }
        }
       boolean reviewExists = reviewRepository.existsByAppointmentId(appointment.getId());
        
        // Set the flag on the DTO before returning it.
        dto.setHasReview(reviewExists);
        
        return dto;
        
    }
}
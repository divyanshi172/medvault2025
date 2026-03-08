// File: src/main/java/com/medvault/service/ScheduleService.java
package com.medvault.service;

import com.medvault.dto.AvailableSlotDto;
import com.medvault.dto.ScheduleDto;
import com.medvault.model.Appointment;
import com.medvault.model.DoctorSchedule;
import com.medvault.model.Schedule;
import com.medvault.model.User;
import com.medvault.repository.AppointmentRepository;
import com.medvault.repository.DoctorScheduleRepository;
import com.medvault.repository.ScheduleRepository;
import com.medvault.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import com.medvault.model.ProfessionalProfile;
import com.medvault.model.VerificationStatus;
import com.medvault.repository.ProfessionalProfileRepository;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ScheduleService {

    private static final Logger logger = LoggerFactory.getLogger(ScheduleService.class);
@Autowired
    private  ScheduleRepository scheduleRepository;
@Autowired
    private  DoctorScheduleRepository doctorScheduleRepository;
@Autowired
    private  UserRepository userRepository;
@Autowired
    private  AppointmentRepository appointmentRepository;
@Autowired 
private ProfessionalProfileRepository profileRepository;
    /**
     * This method dynamically calculates available slots for a doctor on a specific date.
     * It uses the doctor's weekly template and checks for existing appointments.
     * It then "gets or creates" a persistent Schedule entity for each available slot,
     * so the frontend has a stable ID to use for booking.
     */
@Transactional
public List<AvailableSlotDto> getAvailableSlotsForDate(Long doctorId, LocalDate date) {
    DayOfWeek dayOfWeek = date.getDayOfWeek();
    User doctor = userRepository.findById(doctorId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor not found with id: " + doctorId));
    
    DoctorSchedule template = doctorScheduleRepository.findByDoctorIdAndDayOfWeek(doctorId, dayOfWeek)
            .orElse(null);

    if (template == null || !template.getIsAvailable()) {
        return new ArrayList<>();
    }

    List<LocalTime> allPossibleStartTimes = new ArrayList<>();
    LocalTime currentTime = template.getStartTime();
    while (currentTime.isBefore(template.getEndTime())) {
        allPossibleStartTimes.add(currentTime);
        currentTime = currentTime.plusMinutes(template.getSlotDuration());
    }

    // ✅ FIX: Update repository method to query by doctor.id
    Set<LocalTime> bookedStartTimes = appointmentRepository
            .findByDoctor_IdAndAppointmentDateTimeBetween(doctorId, date.atStartOfDay(), date.atTime(23, 59, 59))
            .stream()
            .map(app -> app.getAppointmentDateTime().toLocalTime())
            .collect(Collectors.toSet());

    return allPossibleStartTimes.stream()
        .filter(startTime -> !bookedStartTimes.contains(startTime))
        .map(startTime -> {
            Schedule specificSlot = scheduleRepository.findByDoctor_IdAndDateAndStartTime(doctorId, date, startTime)
            		// File: ScheduleService.java
            		.orElseGet(() -> {
            		    Schedule newSlot = new Schedule();
            		    newSlot.setDoctor(doctor); // <-- THIS IS THE FIX!
            		    newSlot.setDate(date);
            		    newSlot.setStartTime(startTime);
            		    newSlot.setEndTime(startTime.plusMinutes(template.getSlotDuration()));
            		    newSlot.setAvailable(true);
            		    return scheduleRepository.save(newSlot);
            		});
            return new AvailableSlotDto(specificSlot.getId(), specificSlot.getStartTime());
        })
        .collect(Collectors.toList());
}
    
    // --- All methods below manage the Doctor's Weekly Schedule TEMPLATES ---

    @Transactional
    public ScheduleDto createSchedule(ScheduleDto dto, Long doctorId) {
    	
    	ProfessionalProfile profile = profileRepository.findByUserId(doctorId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile not found"));

            if (profile.getVerificationStatus() != VerificationStatus.APPROVED) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, 
                    "Action Denied: You must complete document verification before creating slots.");
            }
        logger.info("Creating weekly schedule template for doctor ID: {}", doctorId);
        User doctor = userRepository.findById(doctorId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor not found"));

        if (doctorScheduleRepository.existsByDoctorIdAndDayOfWeek(doctorId, dto.getDayOfWeek())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Schedule template already exists for this day. Please update it instead.");
        }

        DoctorSchedule template = new DoctorSchedule();
        template.setDoctor(doctor);
        template.setDayOfWeek(dto.getDayOfWeek());
        template.setStartTime(dto.getStartTime());
        template.setEndTime(dto.getEndTime());
        template.setSlotDuration(dto.getSlotDuration());
        template.setIsAvailable(dto.getIsAvailable());

        DoctorSchedule savedTemplate = doctorScheduleRepository.save(template);
        return mapToDto(savedTemplate);
    }
    
    public List<ScheduleDto> getDoctorSchedules(Long doctorId) {
        logger.info("Fetching weekly schedule templates for doctor ID: {}", doctorId);
        List<DoctorSchedule> templates = doctorScheduleRepository.findByDoctorId(doctorId);
        return templates.stream()
            .map(this::mapToDto)
            .collect(Collectors.toList());
    }

    @Transactional
    public ScheduleDto updateSchedule(Long scheduleId, ScheduleDto dto, Long doctorId) {
        logger.info("Updating schedule template ID: {} for doctor ID: {}", scheduleId, doctorId);
        DoctorSchedule template = doctorScheduleRepository.findById(scheduleId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Schedule template not found"));

        if (!template.getDoctor().getId().equals(doctorId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Unauthorized to update this schedule template");
        }
        
        template.setStartTime(dto.getStartTime());
        template.setEndTime(dto.getEndTime());
        template.setSlotDuration(dto.getSlotDuration());
        template.setIsAvailable(dto.getIsAvailable());
        template.setNotes(dto.getNotes());

        DoctorSchedule updatedTemplate = doctorScheduleRepository.save(template);
        return mapToDto(updatedTemplate);
    }

    @Transactional
    public void deleteSchedule(Long scheduleId, Long doctorId) {
        logger.info("Deleting schedule template ID: {} for doctor ID: {}", scheduleId, doctorId);
        DoctorSchedule template = doctorScheduleRepository.findById(scheduleId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Schedule template not found"));

        if (!template.getDoctor().getId().equals(doctorId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Unauthorized to delete this schedule template");
        }
        doctorScheduleRepository.delete(template);
    }

    @Transactional
    public ScheduleDto toggleAvailability(Long scheduleId, Long doctorId, Boolean isAvailable) {
        logger.info("Toggling availability for schedule template ID: {} by doctor ID: {}", scheduleId, doctorId);
        DoctorSchedule template = doctorScheduleRepository.findById(scheduleId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Schedule template not found"));

        if (!template.getDoctor().getId().equals(doctorId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Unauthorized to modify this schedule template");
        }

        template.setIsAvailable(isAvailable);
        DoctorSchedule updatedTemplate = doctorScheduleRepository.save(template);
        return mapToDto(updatedTemplate);
    }

    private ScheduleDto mapToDto(DoctorSchedule schedule) {
        ScheduleDto dto = new ScheduleDto();
        dto.setId(schedule.getId());
        dto.setDayOfWeek(schedule.getDayOfWeek());
        dto.setStartTime(schedule.getStartTime());
        dto.setEndTime(schedule.getEndTime());
        dto.setSlotDuration(schedule.getSlotDuration());
        dto.setMaxPatients(schedule.getMaxPatients()); // Keep all fields
        dto.setIsAvailable(schedule.getIsAvailable());
        dto.setNotes(schedule.getNotes());
        return dto;
    }
}
// File: src/main/java/com/medvault/controller/ScheduleController.java

package com.medvault.controller;

import com.medvault.dto.AvailableSlotDto;
import com.medvault.dto.ScheduleDto;
import com.medvault.security.UserPrincipal;
import com.medvault.service.ScheduleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/schedules")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ScheduleController {

    private static final Logger logger = LoggerFactory.getLogger(ScheduleController.class);
@Autowired
    private  ScheduleService scheduleService;

    @GetMapping("/available-slots/{doctorId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<AvailableSlotDto>> getAvailableSlots(
            @PathVariable Long doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        logger.info("Fetching available slots for doctor ID: {} on date: {}", doctorId, date);
        List<AvailableSlotDto> slots = scheduleService.getAvailableSlotsForDate(doctorId, date);
        return ResponseEntity.ok(slots);
    }

    @PostMapping
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<ScheduleDto> createSchedule(
            @Valid @RequestBody ScheduleDto dto,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        logger.info("Creating schedule template for user: {}", userPrincipal.getUsername());
        ScheduleDto response = scheduleService.createSchedule(dto, userPrincipal.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<List<ScheduleDto>> getMySchedules(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        logger.info("Fetching schedule templates for user: {}", userPrincipal.getUsername());
        List<ScheduleDto> schedules = scheduleService.getDoctorSchedules(userPrincipal.getId());
        return ResponseEntity.ok(schedules);
    }

    @GetMapping("/doctor/{doctorId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<ScheduleDto>> getDoctorSchedules(@PathVariable Long doctorId) {
        logger.info("Fetching schedule templates for doctor ID: {}", doctorId);
        List<ScheduleDto> schedules = scheduleService.getDoctorSchedules(doctorId);
        return ResponseEntity.ok(schedules);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<ScheduleDto> updateSchedule(
            @PathVariable Long id,
            @Valid @RequestBody ScheduleDto dto,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        logger.info("Updating schedule template ID: {} for user: {}", id, userPrincipal.getUsername());
        ScheduleDto response = scheduleService.updateSchedule(id, dto, userPrincipal.getId());
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/availability")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<ScheduleDto> toggleAvailability(
            @PathVariable Long id,
            @RequestParam Boolean isAvailable,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        logger.info("Toggling availability for template ID: {} for user: {}", id, userPrincipal.getUsername());
        ScheduleDto response = scheduleService.toggleAvailability(id, userPrincipal.getId(), isAvailable);
        return ResponseEntity.ok(response);

    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<Void> deleteSchedule(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        logger.info("Deleting schedule template ID: {} for user: {}", id, userPrincipal.getUsername());
        scheduleService.deleteSchedule(id, userPrincipal.getId());
        return ResponseEntity.noContent().build();
    }
}
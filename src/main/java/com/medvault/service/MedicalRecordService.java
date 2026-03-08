// REPLACE THE ENTIRE FILE: src/main/java/com/medvault/service/MedicalRecordService.java

package com.medvault.service;

import com.medvault.dto.CreateMedicalRecordRequest;
import com.medvault.dto.MedicalRecordDto;
import com.medvault.exception.ResourceNotFoundException;
import com.medvault.model.*;
import com.medvault.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MedicalRecordService {

    private final MedicalRecordRepository medicalRecordRepository;
    private final AppointmentRepository appointmentRepository;
    private final PermissionService permissionService;
    private final PatientProfileRepository patientProfileRepository;
    /**
     * ✅ NEW METHOD
     * This is the method your controller needs to fetch records for a specific patient.
     */
    @Transactional(readOnly = true)
    public List<MedicalRecordDto> getRecordsForPatient(Long patientProfileId) {
        // Step 2: Find the profile using the patientProfileId.
        PatientProfile patientProfile = patientProfileRepository.findById(patientProfileId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient profile not found with ID: " + patientProfileId));

        // Step 3: Get the correct User ID from the profile.
        Long patientUserId = patientProfile.getUser().getId();
        
        // Step 4: Use the correct patientUserId to find the medical records.
        // The repository method name assumes it's finding records by the User ID of the patient.
        List<MedicalRecord> records = medicalRecordRepository.findByAppointment_Patient_Id(patientUserId);
        
        // This now correctly calls your existing 'mapToDto' helper method.
        return records.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }


	@Transactional
	public MedicalRecordDto createMedicalRecord(Long doctorId, CreateMedicalRecordRequest request) {
	    Appointment appointment = appointmentRepository
	            .findById(request.getAppointmentId())
	            .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with ID: " + request.getAppointmentId()));

        if (!appointment.getDoctor().getId().equals(doctorId)) {
            throw new AccessDeniedException("You are not authorized to create a record for this appointment.");
        }

	    if (medicalRecordRepository.existsByAppointment(appointment)) {
	        throw new IllegalStateException("A medical record for this appointment already exists.");
	    }

	    MedicalRecord record = new MedicalRecord();
	    record.setAppointment(appointment);
	    record.setDiagnosis(request.getDiagnosis());
	    record.setPrescription(request.getPrescription());
	    record.setGeneralNotes(request.getGeneralNotes());

	    MedicalRecord savedRecord = medicalRecordRepository.save(record);
	    return mapToDto(savedRecord);
	}

	 @Transactional
	    public MedicalRecordDto updateMedicalRecord(Long recordId, Long requestingDoctorId, CreateMedicalRecordRequest request) {
	        MedicalRecord record = medicalRecordRepository.findByIdWithAppointmentAndDoctor(recordId)
	                .orElseThrow(() -> new ResourceNotFoundException("Medical record not found with id: " + recordId));

	        if (!record.getAppointment().getDoctor().getId().equals(requestingDoctorId)) {
	            throw new AccessDeniedException("You do not have permission to edit this medical record.");
	        }
	        
	        MedicalRecord updatedRecord = mapFromRequest(record, request);
	        return mapToDto(medicalRecordRepository.save(updatedRecord));
	    }

    @Transactional
    public void deleteMedicalRecord(Long recordId, Long requestingDoctorId) {
        MedicalRecord record = medicalRecordRepository.findByIdWithAppointmentAndDoctor(recordId)
                .orElseThrow(() -> new ResourceNotFoundException("Medical record not found with id: " + recordId));

        if (!record.getAppointment().getDoctor().getId().equals(requestingDoctorId)) {
            throw new AccessDeniedException("You do not have permission to delete this medical record.");
        }
        
        medicalRecordRepository.delete(record);
    }

    @Transactional(readOnly = true)
    public List<MedicalRecordDto> getMyRecordsForPatient(Long patientId) {
        List<MedicalRecord> records = medicalRecordRepository.findRecordsForPatientWithDetails(patientId);
        return records.stream().map(this::mapToDto).collect(Collectors.toList());
    }

    private MedicalRecord mapFromRequest(MedicalRecord record, CreateMedicalRecordRequest request) {
        record.setDiagnosis(request.getDiagnosis());
        record.setPrescription(request.getPrescription());
        record.setGeneralNotes(request.getGeneralNotes());
        return record;
    }

    // This is your existing helper method to convert an entity to a response DTO.
    private MedicalRecordDto mapToDto(MedicalRecord record) {
        MedicalRecordDto dto = new MedicalRecordDto();
        dto.setId(record.getId());
        dto.setDiagnosis(record.getDiagnosis());
        dto.setPrescription(record.getPrescription());
        dto.setGeneralNotes(record.getGeneralNotes());
        dto.setCreatedAt(record.getCreatedAt());
        
        if (record.getAppointment() != null) {
            // ✅ POPULATE THE NEW FIELD ✅
            dto.setAppointmentId(record.getAppointment().getId());

            if (record.getAppointment().getDoctor() != null) {
                User doctor = record.getAppointment().getDoctor();
                dto.setDoctorName("Dr. " + doctor.getFirstName() + " " + doctor.getLastName());
            } else {
                dto.setDoctorName("Unknown Doctor");
            }
        } else {
            dto.setDoctorName("Unknown Doctor");
        }
        
        return dto;
    }

}
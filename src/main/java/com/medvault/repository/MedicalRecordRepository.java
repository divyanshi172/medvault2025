package com.medvault.repository;

import com.medvault.model.Appointment;
import com.medvault.model.MedicalRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MedicalRecordRepository extends JpaRepository<MedicalRecord, Long> {
	List<MedicalRecord> findByAppointment_Patient_Id(Long patientProfileId);
    // Find all records for a specific patient by traversing the relationship
    // MedicalRecord -> Appointment -> patientId
    List<MedicalRecord> findByAppointment_PatientIdOrderByCreatedAtDesc(Long patientId);
   // List<MedicalRecord> findByAppointment_Patient_Id(Long patientProfileId);
    boolean existsByAppointmentId(Long appointmentId);
    @Query("SELECT mr FROM MedicalRecord mr JOIN FETCH mr.appointment app JOIN FETCH app.doctor WHERE app.patient.id = :patientId ORDER BY mr.createdAt DESC")
    List<MedicalRecord> findRecordsForPatientWithDetails(@Param("patientId") Long patientId);
    boolean existsByAppointment(Appointment appointment);
    @Query("SELECT mr FROM MedicalRecord mr JOIN mr.appointment app WHERE app.patient.id = :patientId AND app.doctor.id = :doctorId")
    List<MedicalRecord> findByPatientAndDoctorIds(@Param("patientId") Long patientId, @Param("doctorId") Long doctorId);

    // ✅ PERFORMANCE FIX: This is the best query for getting records for a patient's view.
//    @Query("SELECT mr FROM MedicalRecord mr JOIN FETCH mr.appointment app JOIN FETCH app.doctor WHERE app.patient.id = :patientId ORDER BY mr.createdAt DESC")
//    List<MedicalRecord> findRecordsForPatientWithDetails(@Param("patientId") Long patientId);

    // NEW EFFICIENT QUERY: For updating/deleting a single record.
    @Query("SELECT mr FROM MedicalRecord mr JOIN FETCH mr.appointment app JOIN FETCH app.doctor WHERE mr.id = :recordId")
    Optional<MedicalRecord> findByIdWithAppointmentAndDoctor(@Param("recordId") Long recordId);
}
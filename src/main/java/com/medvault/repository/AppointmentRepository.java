// File: src/main/java/com/medvault/repository/AppointmentRepository.java

package com.medvault.repository;

import com.medvault.model.Appointment;
import com.medvault.model.AppointmentStatus;
import com.medvault.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    // This is the missing method that your NotificationScheduler needs.
	
	  @Query("SELECT a FROM Appointment a " +
	           "JOIN FETCH a.patient p " +                      // Eagerly fetch the patient User
	           "LEFT JOIN FETCH p.patientProfile " +            // Eagerly fetch their PatientProfile
	           "JOIN FETCH a.doctor d " +                       // Eagerly fetch the doctor User
	           "LEFT JOIN FETCH d.professionalProfile " +       // Eagerly fetch their ProfessionalProfile
	           "WHERE a.status = :status AND a.appointmentDateTime BETWEEN :start AND :end")
	    List<Appointment> findUpcomingAppointmentsWithDetails(
	        @Param("status") AppointmentStatus status, 
	        @Param("start") LocalDateTime start, 
	        @Param("end") LocalDateTime end
	    );
//    @Query("SELECT a FROM Appointment a JOIN FETCH a.patient JOIN FETCH a.doctor " +
//           "WHERE a.status = :status AND a.appointmentDateTime BETWEEN :start AND :end")
//    List<Appointment> findUpcomingAppointmentsWithDetails(
//            @Param("status") AppointmentStatus status,
//            @Param("start") LocalDateTime start,
//            @Param("end") LocalDateTime end);
    // --- Derived Query Methods (Updated for new Entity Structure) ---
    // Spring Data JPA can derive these queries from the method names by navigating the object graph.
	 long countByStatus(AppointmentStatus status);
    Optional<Appointment> findByIdAndPatient_Id(Long appointmentId, Long patientId);
    
    List<Appointment> findByDoctor_IdAndAppointmentDateTimeBetween(Long doctorId, LocalDateTime start, LocalDateTime end);
    
    boolean existsByDoctorAndAppointmentDateTime(User doctor, LocalDateTime appointmentDateTime);

    long countByDoctor_Id(Long doctorId);
    
    long countByDoctor_IdAndStatus(Long doctorId, AppointmentStatus status);

    Optional<Appointment> findTopByDoctor_IdAndPatient_IdAndStatusOrderByAppointmentDateTimeDesc(Long doctorId, Long patientId, AppointmentStatus status);

    boolean existsByPatient_IdAndDoctor_Id(Long patientId, Long doctorId);


    // --- Custom @Query Methods (For complex or high-performance queries) ---

    @Query("SELECT DISTINCT a.patient.id FROM Appointment a WHERE a.doctor.id = :doctorId AND a.status IN :statuses")
    List<Long> findDistinctPatientIdsByDoctorIdAndStatusIn(
        @Param("doctorId") Long doctorId,
        @Param("statuses") List<AppointmentStatus> statuses
    );
    
    @Query("SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END " +
           "FROM Appointment a " +
           "WHERE a.doctor.id = :doctorId " +
           "AND a.status NOT IN (com.medvault.model.AppointmentStatus.CANCELLED, com.medvault.model.AppointmentStatus.REJECTED) " +
           "AND a.appointmentDateTime < :endTime AND a.endTime > :startTime")
    boolean hasConflictingAppointment(@Param("doctorId") Long doctorId, @Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    Optional<Appointment> findFirstByPatientIdAndStartTimeAfterOrderByStartTimeAsc(Long patientId, LocalDateTime currentTime);
    // --- HIGH-PERFORMANCE "JOIN FETCH" QUERIES ---
    // These are essential for preventing N+1 performance bugs in your services.
    List<Appointment> findByPatientId(Long patientProfileId);
    @Query("SELECT a FROM Appointment a JOIN FETCH a.patient JOIN FETCH a.doctor WHERE a.id = :id")
    Optional<Appointment> findByIdWithDetails(@Param("id") Long id);
    List<Appointment> findByStatus(AppointmentStatus status);
    @Query("SELECT a FROM Appointment a JOIN FETCH a.patient JOIN FETCH a.doctor WHERE a.doctor.id = :doctorId ORDER BY a.appointmentDateTime DESC")
    List<Appointment> findByDoctorIdWithDetails(@Param("doctorId") Long doctorId);
  //  List<Appointment> findByPatientId(Long patientId);
    @Query("SELECT a FROM Appointment a JOIN FETCH a.patient JOIN FETCH a.doctor WHERE a.patient.id = :patientId ORDER BY a.appointmentDateTime DESC")
    List<Appointment> findByPatientIdWithDetails(@Param("patientId") Long patientId);
    List<Appointment> findByPatient_Id(Long patientProfileId);
    @Query("SELECT a FROM Appointment a JOIN FETCH a.patient JOIN FETCH a.doctor")
    List<Appointment> findAllWithDetails();

    @Query("SELECT a FROM Appointment a JOIN FETCH a.patient JOIN FETCH a.doctor WHERE a.status = :status")
    List<Appointment> findByStatusWithDetails(@Param("status") AppointmentStatus status);

    @Query("SELECT a FROM Appointment a JOIN FETCH a.patient JOIN FETCH a.doctor WHERE a.doctor.id = :doctorId AND a.status = :status ORDER BY a.appointmentDateTime DESC")
    List<Appointment> findDoctorAppointmentsByStatusWithDetails(@Param("doctorId") Long doctorId, @Param("status") AppointmentStatus status);
}
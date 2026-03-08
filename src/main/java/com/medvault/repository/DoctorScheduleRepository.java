// File: src/main/java/com/medvault/repository/ScheduleRepository.java
package com.medvault.repository;

import com.medvault.model.DoctorSchedule;
import com.medvault.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DoctorScheduleRepository extends JpaRepository<DoctorSchedule, Long> {
	
    // ✅ THIS IS THE SINGLE, CORRECT METHOD FOR FINDING SCHEDULES BY DOCTOR ID.
    // It is explicit and removes all ambiguity that causes the 500 error.
    @Query("SELECT s FROM DoctorSchedule s WHERE s.doctor.id = :doctorId")
    List<DoctorSchedule> findByDoctorId(@Param("doctorId") Long doctorId);
    Optional<DoctorSchedule> findByDoctorIdAndDayOfWeek(Long doctorId, DayOfWeek dayOfWeek);

    List<DoctorSchedule> findByDoctor(User doctor);
    // This method is used by other parts of your service. It is also correct.
    List<DoctorSchedule> findByDoctorIdAndIsAvailable(Long doctorId, Boolean isAvailable);
    List<DoctorSchedule> findByDoctorIdAndDate(Long doctorId, LocalDate date);
    boolean existsByDoctorIdAndDayOfWeek(Long doctorId, DayOfWeek dayOfWeek);
    
    // This method is used by other parts of your service. It is also correct.
    Optional<DoctorSchedule> findByDoctorAndDayOfWeek(User doctor, DayOfWeek dayOfWeek);
    
    // ❗️ REMOVED: The duplicate findByDoctorId(Long doctorId) and findByDoctor(User doctor) 
    // without the @Query annotation, as they were conflicting with the correct one above.
}
// ✅ CREATE THIS NEW FILE: src/main/java/com/medvault/repository/ScheduleRepository.java
package com.medvault.repository;

import com.medvault.model.Schedule;
import com.medvault.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

public interface ScheduleRepository extends JpaRepository<Schedule, Long> {
    // This method finds a specific, generated slot for a given date and time.
	 Optional<Schedule> findByDoctor_IdAndDateAndStartTime(Long doctorId, LocalDate date, LocalTime startTime);
	 Optional<Schedule> findByDoctorIdAndDateAndStartTime(Long doctorId, LocalDate date, LocalTime startTime);
    Optional<Schedule> findByDoctorAndDateAndStartTime(User doctor, LocalDate date, LocalTime startTime);
}
package com.medvault.scheduler;

import com.medvault.model.Appointment;
import com.medvault.model.AppointmentStatus;
import com.medvault.repository.AppointmentRepository;
import com.medvault.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor // This will now create a constructor for the final fields below
@Slf4j
public class NotificationScheduler {
    
    // ✅ 1. Mark fields as 'final'
    // ✅ 2. Remove '@Autowired'
    private final AppointmentRepository appointmentRepository;
    private final NotificationService notificationService;

    // Runs every minute for testing. Change back to "0 0 8 * * ?" for production.
    @Scheduled(cron = "0 * * * * ?") 
    public void sendDailyAppointmentReminders() {
        // 'log' will now work correctly because the class is properly initialized.
        log.info("Running daily appointment reminder job...");
        LocalDateTime start = LocalDateTime.now();
        LocalDateTime end = start.plusDays(1);

        // Make sure to use the status that represents a confirmed appointment
        List<Appointment> upcomingAppointments = appointmentRepository
                .findUpcomingAppointmentsWithDetails(AppointmentStatus.APPROVED, start, end); 
        
        if (upcomingAppointments.isEmpty()) {
            log.info("No upcoming appointments found to send reminders for.");
            return;
        }

        log.info("Found {} upcoming appointments. Sending reminders...", upcomingAppointments.size());
        for (Appointment appt : upcomingAppointments) {
            notificationService.sendAppointmentReminders(appt);
        }
        log.info("Finished sending appointment reminders.");
    }
}
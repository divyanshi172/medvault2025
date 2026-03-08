package com.medvault.service;

import com.medvault.model.Appointment;
import com.medvault.model.Notification;
import com.medvault.model.User;
import com.medvault.repository.NotificationRepository;
import com.medvault.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final JavaMailSender mailSender;

    @Autowired
    public NotificationService(NotificationRepository notificationRepository, UserRepository userRepository, JavaMailSender mailSender) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
        this.mailSender = mailSender;
    }

    // --- IN-APP NOTIFICATION METHODS ---
    public void createInAppNotification(User user, String message, String link) {
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setMessage(message);
        notification.setLink(link);
        notification.setRead(false);
        notificationRepository.save(notification);
        log.info("Created in-app notification for user: {}", user.getEmail());
    }

    // ... (other notification methods like getNotificationsForUser, markAsRead, etc., are unchanged)
     public List<Notification> getNotificationsForUser(String username) {
        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        return notificationRepository.findAllByUserOrderByCreatedAtDesc(user);
    }
    
    @Transactional
    public void markAsRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new EntityNotFoundException("Notification not found: " + notificationId));
        notification.setRead(true);
    }
    
    @Transactional
    public void markAllAsReadForUser(String username) {
        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        List<Notification> unread = notificationRepository.findByUserAndIsRead(user, false);
        if (!unread.isEmpty()) {
            unread.forEach(notification -> notification.setRead(true));
            notificationRepository.saveAll(unread);
        }
    }


    // --- EMAIL NOTIFICATION METHOD ---
    private void sendAppointmentReminderEmail(Appointment appointment) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("no-reply@medvault.com");
            // ✅ CORRECT: Get the User object directly, then get the email.
            message.setTo(appointment.getPatient().getEmail());
            message.setSubject("Reminder: Your Appointment at MedVault");

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEEE, MMMM d 'at' h:mm a");
            String formattedDateTime = appointment.getAppointmentDateTime().format(formatter);
            
            String text = """
                    Hello %s,

                    This is a reminder for your upcoming appointment with Dr. %s on %s.

                    If you need to reschedule, please visit our portal.

                    Thank you,
                    The MedVault Team
                    """.formatted(
                    // ✅ CORRECT: Get the User object directly, then get the name.
                    appointment.getPatient().getName(),
                    appointment.getDoctor().getName(),
                    formattedDateTime
            );

            message.setText(text);
            mailSender.send(message);
            log.info("Sent appointment reminder email to: {}", appointment.getPatient().getEmail());
        } catch (Exception e) {
            log.error("Failed to send reminder email for appointment ID {}: {}", appointment.getId(), e.getMessage());
        }
    }

    // --- SCHEDULER-FACING METHOD (CORRECTED) ---
    public void sendAppointmentReminders(Appointment appointment) {
        // ✅ --- THIS IS THE FIX ---
        // `appointment.getPatient()` returns a User object directly.
        // There is no need to call .getUser() again.
        User patientUser = appointment.getPatient();
        User doctorUser = appointment.getDoctor();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("h:mm a 'on' EEEE, MMMM d");
        String formattedTime = appointment.getAppointmentDateTime().format(formatter);

        // ✅ Now we call .getName() on the User objects, which works because of our custom getter.
        String patientMessage = "Reminder: You have an appointment with Dr. " + doctorUser.getName() + " at " + formattedTime + ".";
        createInAppNotification(patientUser, patientMessage, "/my-appointments");

        String doctorMessage = "Reminder: You have an appointment with " + patientUser.getName() + " at " + formattedTime + ".";
        createInAppNotification(doctorUser, doctorMessage, "/doctor/dashboard");

        sendAppointmentReminderEmail(appointment);
    }
}
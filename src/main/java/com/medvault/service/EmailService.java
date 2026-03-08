package com.medvault.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;
    @Async
    public void sendDoctorInvitation(String toEmail, String registrationLink) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("gouravdangi1505@gmail.com"); // Your configured email
            message.setTo(toEmail);
            message.setSubject("Invitation to Join MedVault Medical Staff");
            
            String body = "Dear Doctor,\n\n" +
                    "You have been invited to join the MedVault Hospital Management System.\n" +
                    "Please click the link below to create your secure account:\n\n" +
                    registrationLink + "\n\n" +
                    "If you did not request this, please ignore this email.\n\n" +
                    "Regards,\nMedVault Admin Team";

            message.setText(body);
            mailSender.send(message);
            System.out.println("Invitation email sent to " + toEmail);
        } catch (Exception e) {
            System.err.println("Error sending invitation: " + e.getMessage());
        }
    }
    @Async 
    public void sendAppointmentNotification(String toEmail, String patientName, String doctorName, String appointmentDate, String status, String reason) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("gouravdangi1505@gmail.com"); // Your email
            message.setTo(toEmail);
            message.setSubject("MedVault Appointment Update: " + status);

            String body = "";
            
            // Logic to customize the message based on Approval or Rejection
            if ("APPROVED".equalsIgnoreCase(status)) {
                body = String.format("Dear %s,\n\nGreat news! Your appointment with Dr. %s on %s has been APPROVED.\n\nPlease arrive 15 minutes early.\n\nRegards,\nMedVault Team",
                        patientName, doctorName, appointmentDate);
            } else {
                // For rejection, we include the reason
                body = String.format("Dear %s,\n\nWe regret to inform you that your appointment with Dr. %s on %s has been REJECTED.\n\nReason: %s\n\nPlease login to book a different slot.\n\nRegards,\nMedVault Team",
                        patientName, doctorName, appointmentDate, (reason != null ? reason : "Doctor unavailable"));
            }

            message.setText(body);
            mailSender.send(message);
            System.out.println("Email sent successfully to " + toEmail);
            
        } catch (Exception e) {
            System.err.println("Failed to send email: " + e.getMessage());
        }
    }
    @Async
    public void sendVerificationStatusEmail(String toEmail, String doctorName, boolean isApproved, String reason) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("gouravdangi1505@gmail.com");
            message.setTo(toEmail);
            
            if (isApproved) {
                message.setSubject("MedVault: Account Verified ✅");
                message.setText("Dear Dr. " + doctorName + ",\n\n" +
                        "Congratulations! Your documents have been verified by our Admin team.\n" +
                        "You can now access your dashboard to create appointment slots.\n\n" +
                        "Welcome to MedVault!");
            } else {
                message.setSubject("MedVault: Document Verification Rejected ❌");
                message.setText("Dear Dr. " + doctorName + ",\n\n" +
                        "We regret to inform you that your document verification was unsuccessful.\n\n" +
                        "Reason: " + reason + "\n\n" +
                        "Please login to your dashboard and re-upload valid documents.\n\n" +
                        "Regards,\nMedVault Admin Team");
            }
            
            mailSender.send(message);
        } catch (Exception e) {
            System.err.println("Error sending verification email: " + e.getMessage());
        }
    }
}
// File: src/main/java/com/medvault/model/Appointment.java

package com.medvault.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "appointments")
@Getter
@Setter
@ToString(exclude = {"patient", "doctor"}) // Prevents infinite loops in logs
@NoArgsConstructor // JPA requires a no-arg constructor
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ✅ CORRECT: This is the proper way to define the relationship.
    // Hibernate will automatically manage the 'patient_id' foreign key column.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private User patient;

    // ✅ CORRECT: This is the proper way to define the relationship.
    // Hibernate will automatically manage the 'doctor_id' foreign key column.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id", nullable = false)
    private User doctor;

    @Column(name = "schedule_id")
    private Long scheduleId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AppointmentStatus status;

    @Column(nullable = false)
    private LocalDateTime appointmentDateTime;

    @Column(nullable = true)
    private LocalDate appointmentDate;
    @Column(nullable = false, columnDefinition = "DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6)")
    private LocalDateTime startTime;
    private LocalDateTime endTime;

    @Column(length = 500)
    private String reason;
   
    @Column(columnDefinition = "TEXT")
    private String patientNotes;

    @Column(columnDefinition = "TEXT")
    private String doctorNotes;

    @Column(length = 500)
    private String rejectionReason;
    
    // ✅ NEW: Added the 'hasReview' flag, crucial for the review feature.
    @Column(name = "has_review", nullable = false)
    private boolean hasReview = false;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime approvedAt;
    private LocalDateTime rejectedAt;
    private LocalDateTime cancelledAt;
    private LocalDateTime completedAt;
 // Inside Appointment.java
//    @Column(name = "start_time", nullable = false)
//    private LocalTime startTime;
    @PrePersist
    public void onPrePersist() {
        createdAt = LocalDateTime.now();
        if (appointmentDateTime != null) {
            this.appointmentDate = appointmentDateTime.toLocalDate();
        }
    }

    @PreUpdate
    public void onPreUpdate() {
        if (appointmentDateTime != null) {
            this.appointmentDate = appointmentDateTime.toLocalDate();
        }
    }

    // ✅ All manual getters and setters have been removed because Lombok handles them.
}
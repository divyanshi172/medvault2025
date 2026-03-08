package com.medvault.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import java.time.LocalDateTime;

@Entity
@Table(name = "patient_documents")
@Getter
@Setter
@SQLDelete(sql = "UPDATE patient_documents SET deleted = true WHERE id=?")
@Where(clause = "deleted=false")
public class PatientDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // This is the "owning" side of the relationship
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private User patient;

    @Column(name = "category", nullable = false)
    private String category; // e.g., "PRESCRIPTION", "TEST_REPORT"

    private String fileType; // e.g., "application/pdf"

    @Column(nullable = false, unique = true)
    private String storageKey; // Unique key for the file in S3 or local storage

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime uploadTimestamp;

    private boolean deleted = false;

    // ✅ All manual getters and setters have been removed.
    // Lombok's @Getter and @Setter annotations handle them automatically.
}
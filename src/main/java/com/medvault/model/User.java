package com.medvault.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
// Exclude related entities from default methods to prevent infinite loops
@ToString(exclude = {"patientProfile", "professionalProfile", "schedules"})
@EqualsAndHashCode(exclude = {"patientProfile", "professionalProfile", "schedules"})
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(unique = true, nullable = false)
    private String username;

    @NotBlank
    @Email
    @Column(unique = true, nullable = false)
    private String email;

    @NotBlank
    @Column(nullable = false)
    private String password;
    @Column(length = 100)
    private String specialty;
    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    @Column(name = "phone_number")
    private String phoneNumber;

    // EAGER fetch is often okay for roles, as a user usually has few of them.
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "user_roles",
        joinColumns = @JoinColumn(name = "user_id"),
        inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles = new HashSet<>();

    @Column(name = "is_active")
    private Boolean isActive = true;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // --- Relationships ---

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference("user-patientProfile")
    private PatientProfile patientProfile;
    @OneToMany(mappedBy = "patient", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PatientDocument> documents;
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference("user-professionalProfile")
    private ProfessionalProfile professionalProfile;

    // RECOMMENDED: Change FetchType to LAZY for collections to improve performance.
    // Every time you load a doctor, you don't want to load all their thousands of schedules.
    @OneToMany(mappedBy = "doctor", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<Schedule> schedules;


    // ✅ --- CUSTOM GETTER TO SOLVE THE `getName()` ERROR ---
    /**
     * This is a "transient" getter. It's not mapped to a database column,
     * but it provides a convenient way to get the user's full name.
     * The NotificationService can now safely call user.getName().
     */
    @Transient // Tells JPA to ignore this method for database mapping
    public String getName() {
        if (firstName != null && lastName != null) {
            return firstName + " " + lastName;
        }
        if (firstName != null) {
            return firstName;
        }
        if (lastName != null) {
            return lastName;
        }
        return username; // Fallback to username if names are not set
    }
    @Transient
    public String getFullName() {
        return this.getName(); // Simply reuses the logic above
    }
    // ✅ --- ALL MANUAL GETTERS AND SETTERS HAVE BEEN DELETED ---
    // Lombok provides them automatically, so keeping them is redundant.
}
// File: src/main/java/com/medvault/dto/AdminStatsDto.java

package com.medvault.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data // Provides getters, setters, toString, etc.
@AllArgsConstructor // Provides a constructor with all arguments.
@NoArgsConstructor // Provides a default no-argument constructor.
public class AdminStatsDto {
    private long totalAppointments;
    private long totalPatients;
    private long totalDoctors;
    private long pendingDoctors;
    private long pendingAppointments;
    
    // ✅ FIX: All manual getters, setters, and constructors are removed.
    // Lombok generates them automatically, making the code clean.
}
// File: src/main/java/com/medvault/dto/AppointmentSummaryDto.java
package com.medvault.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class AppointmentSummaryDto {
    private Long id;
    private LocalDateTime startTime;
    private String doctorName;
    private String specialty; // e.g., "Cardiology"
}
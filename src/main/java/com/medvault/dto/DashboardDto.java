// File: src/main/java/com/medvault/dto/DashboardDto.java
package com.medvault.dto;

import lombok.Data;
import java.util.List;

@Data
public class DashboardDto {
    private String patientName;
    private AppointmentSummaryDto upcomingAppointment; // The very next appointment
    private HealthSummaryDto healthSummary;
    private long newDocumentsCount; // e.g., new lab results
    private int unreadMessagesCount;
    // We can add a list of actionable items later
}
// File: src/main/java/com/medvault/dto/AppointmentRequestDto.java
package com.medvault.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AppointmentRequestDto {
    @NotNull(message = "A time slot must be selected.")
    private Long scheduleId;

    @NotNull(message = "Reason for visit is required.")
    @Size(max = 500)
    private String reason;

    @Size(max = 1000)
    private String notes;

	public Long getScheduleId() {
		return scheduleId;
	}

	public void setScheduleId(Long scheduleId) {
		this.scheduleId = scheduleId;
	}

	public String getReason() {
		return reason;
	}

	public void setReason(String reason) {
		this.reason = reason;
	}

	public String getNotes() {
		return notes;
	}

	public void setNotes(String notes) {
		this.notes = notes;
	}
    
}
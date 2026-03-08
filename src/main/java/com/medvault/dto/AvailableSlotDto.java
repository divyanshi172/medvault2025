// File: src/main/java/com/medvault/dto/AvailableSlotDto.java

package com.medvault.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AvailableSlotDto {

    /**
     * ✅ A unique, persistent ID for the specific time slot.
     * This is generated when the backend saves the slot and is CRITICAL for the frontend.
     */
    private Long id;

    /**
     * ✅ The start time of the slot, using the correct LocalTime data type.
     * The JsonFormat annotation will correctly convert this to a "HH:mm" string like "09:30".
     */
    @JsonFormat(pattern = "HH:mm")
    private LocalTime startTime;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public LocalTime getStartTime() {
		return startTime;
	}

//	public void setStartTime(String string) {
//		this.startTime = string;
//	}

//	public AvailableSlotDto(Long id, LocalTime startTime) {
//		super();
//		this.id = id;
//		this.startTime = startTime;
//	}
//
//	public AvailableSlotDto() {
//		super();
//		// TODO Auto-generated constructor stub
//	}

	public void setStartTime(LocalTime startTime) {
		this.startTime = startTime;
	}
    

    // --- REMOVED: endTime is not needed by the frontend to display the slots ---
    // --- REMOVED: All manual getters, setters, and constructors are handled by Lombok ---
}
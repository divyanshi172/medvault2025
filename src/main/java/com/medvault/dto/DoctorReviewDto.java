package com.medvault.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class DoctorReviewDto {
    private Long id;
    private int rating;
    private String comment;
    private LocalDateTime reviewDate;
    
    // The key difference: we include the patient's name
    private String patientName;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public int getRating() {
		return rating;
	}

	public void setRating(int rating) {
		this.rating = rating;
	}

	public String getComment() {
		return comment;
	}

	public void setComment(String comment) {
		this.comment = comment;
	}

	public LocalDateTime getReviewDate() {
		return reviewDate;
	}

	public void setReviewDate(LocalDateTime reviewDate) {
		this.reviewDate = reviewDate;
	}

	public String getPatientName() {
		return patientName;
	}

	public void setPatientName(String patientName) {
		this.patientName = patientName;
	} 
    
}
package com.medvault.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DoctorStatsDto {
    private Long doctorId;
    private String doctorName;
    private String specialization;
    private Double averageRating;
    private Long totalFeedbacks;
    private Long totalAppointments;
    private Long completedAppointments;
	public Long getDoctorId() {
		return doctorId;
	}
	public void setDoctorId(Long doctorId) {
		this.doctorId = doctorId;
	}
	public String getDoctorName() {
		return doctorName;
	}
	public void setDoctorName(String doctorName) {
		this.doctorName = doctorName;
	}
	public String getSpecialization() {
		return specialization;
	}
	public void setSpecialization(String specialization) {
		this.specialization = specialization;
	}
	public Double getAverageRating() {
		return averageRating;
	}
	public void setAverageRating(Double averageRating) {
		this.averageRating = averageRating;
	}
	public Long getTotalFeedbacks() {
		return totalFeedbacks;
	}
	public void setTotalFeedbacks(Long totalFeedbacks) {
		this.totalFeedbacks = totalFeedbacks;
	}
	public Long getTotalAppointments() {
		return totalAppointments;
	}
	public void setTotalAppointments(Long totalAppointments) {
		this.totalAppointments = totalAppointments;
	}
	public Long getCompletedAppointments() {
		return completedAppointments;
	}
	public void setCompletedAppointments(Long completedAppointments) {
		this.completedAppointments = completedAppointments;
	}
    
}
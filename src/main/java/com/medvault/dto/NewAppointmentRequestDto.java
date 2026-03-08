package com.medvault.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

//Create a new file: NewAppointmentRequestDto.java
public class NewAppointmentRequestDto {
 
 @NotNull
 private Long doctorId;
 
 @NotNull
 private LocalDate appointmentDate;
 
 @NotNull
 private LocalTime appointmentTime;
 
 @NotBlank
 private String reason;
 
 private String notes;

 public Long getDoctorId() {
	return doctorId;
 }

 public void setDoctorId(Long doctorId) {
	this.doctorId = doctorId;
 }

 public LocalDate getAppointmentDate() {
	return appointmentDate;
 }

 public void setAppointmentDate(LocalDate appointmentDate) {
	this.appointmentDate = appointmentDate;
 }

 public LocalTime getAppointmentTime() {
	return appointmentTime;
 }

 public void setAppointmentTime(LocalTime appointmentTime) {
	this.appointmentTime = appointmentTime;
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
 
 

 // Add Getters and Setters
}
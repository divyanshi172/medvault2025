// In com/medvault/dto/CreateMedicalRecordRequest.java
package com.medvault.dto;

import lombok.Data;

@Data
public class CreateMedicalRecordRequest {
    // ✅ CHANGED: We will send the patient's User ID from the frontend
    private Long patientId; 
    private Long appointmentId; 
    private String diagnosis;
    private String prescription;
    private String generalNotes;
	public Long getPatientId() {
		return patientId;
	}
	public void setPatientId(Long patientId) {
		this.patientId = patientId;
	}
	public String getDiagnosis() {
		return diagnosis;
	}
	public void setDiagnosis(String diagnosis) {
		this.diagnosis = diagnosis;
	}
	public String getPrescription() {
		return prescription;
	}
	public void setPrescription(String prescription) {
		this.prescription = prescription;
	}
	public String getGeneralNotes() {
		return generalNotes;
	}
	public void setGeneralNotes(String generalNotes) {
		this.generalNotes = generalNotes;
	}
    
    // You can remove the manual getters/setters if you use @Data
}
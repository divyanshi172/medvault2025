// Create new file: src/main/java/com/medvault/dto/PatientDocumentDto.java
package com.medvault.dto;

import java.time.LocalDateTime;

public class PatientDocumentDto {
    private Long id;
    private String category;
    private String fileType;
    private String storageKey; // You might want a URL instead, but key is fine
    private LocalDateTime uploadTimestamp;
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public String getCategory() {
		return category;
	}
	public void setCategory(String category) {
		this.category = category;
	}
	public String getFileType() {
		return fileType;
	}
	public void setFileType(String fileType) {
		this.fileType = fileType;
	}
	public String getStorageKey() {
		return storageKey;
	}
	public void setStorageKey(String storageKey) {
		this.storageKey = storageKey;
	}
	public LocalDateTime getUploadTimestamp() {
		return uploadTimestamp;
	}
	public void setUploadTimestamp(LocalDateTime uploadTimestamp) {
		this.uploadTimestamp = uploadTimestamp;
	}

    // Getters and Setters for all fields...
}
// File: src/main/java/com/medvault/dto/HealthSummaryDto.java
package com.medvault.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class HealthSummaryDto {
    private String bloodGroup;
    private String keyAllergies; // We'll just show the first few
    private String keyConditions;
}
package com.medvault.dto;

import java.util.Set;
import com.fasterxml.jackson.annotation.JsonProperty; // ✅ Add Import
import lombok.Data;

@Data
public class SignupRequest {
    private String username;
    private String email;
    private String password;
    private String firstName;
    private String lastName;
    private String phoneNumber;
    private String specialty;

    // ✅ ADD THIS ANNOTATION
    // This tells Java: "Map the JSON field 'roles' to this variable"
    @JsonProperty("roles") 
    private Set<String> roles; 
}
// In: src/main/java/com/medvault/service/UserMapper.java
package com.medvault.service;

import com.medvault.dto.UserResponse;
import com.medvault.model.Role;
import com.medvault.model.User;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
public class UserMapper {

    /**
     * Converts a User entity into a UserResponse DTO.
     * This safely extracts the data we want to send to the frontend,
     * avoiding lazy loading issues.
     */
    public UserResponse toUserResponse(User user) {
        if (user == null) {
            return null;
        }

        UserResponse dto = new UserResponse();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setPhoneNumber(user.getPhoneNumber());
        dto.setCreatedAt(user.getCreatedAt());

        // Safely map roles to a set of strings
        dto.setRoles(user.getRoles().stream()
                .map(Role::getName)
                .map(Enum::name)
                .collect(Collectors.toSet()));
        
        return dto;
    }
}
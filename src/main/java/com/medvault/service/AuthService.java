package com.medvault.service;

import com.medvault.dto.*;
import com.medvault.model.Role;
import com.medvault.model.User;
import com.medvault.repository.RoleRepository;
import com.medvault.repository.UserRepository;
import com.medvault.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtTokenProvider tokenProvider;

    // -------------------- SIGNUP --------------------
    @Transactional
    public MessageResponse registerUser(SignupRequest signupRequest) {
        if (userRepository.existsByUsername(signupRequest.getUsername())) {
            throw new RuntimeException("Username is already taken");
        }

        if (userRepository.existsByEmail(signupRequest.getEmail())) {
            throw new RuntimeException("Email is already in use");
        }
        System.out.println("=======================================");
        System.out.println("DEBUG: Incoming Registration Request");
        System.out.println("DEBUG: Username: " + signupRequest.getUsername());
        System.out.println("DEBUG: Roles from JSON: " + signupRequest.getRoles()); // <--- THIS IS KEY
        System.out.println("=======================================");
        User user = new User();
        user.setUsername(signupRequest.getUsername());
        user.setEmail(signupRequest.getEmail());
        user.setPassword(passwordEncoder.encode(signupRequest.getPassword()));
        user.setFirstName(signupRequest.getFirstName());
        user.setLastName(signupRequest.getLastName());
        user.setPhoneNumber(signupRequest.getPhoneNumber());
        user.setSpecialty(signupRequest.getSpecialty());
        Set<String> strRoles = signupRequest.getRoles();
        Set<Role> roles = new HashSet<>();

        if (strRoles == null || strRoles.isEmpty()) {
            Role patientRole = roleRepository.findByName(Role.RoleName.ROLE_PATIENT)
                    .orElseThrow(() -> new RuntimeException("Role not found"));
            roles.add(patientRole);
        } else {
            strRoles.forEach(role -> {
                switch (role.toLowerCase()) {
                    case "admin":
                        Role adminRole = roleRepository.findByName(Role.RoleName.ROLE_ADMIN)
                                .orElseThrow(() -> new RuntimeException("Role not found"));
                        roles.add(adminRole);
                        break;
                    case "doctor":
                        Role doctorRole = roleRepository.findByName(Role.RoleName.ROLE_DOCTOR)
                                .orElseThrow(() -> new RuntimeException("Role not found"));
                        roles.add(doctorRole);
                        break;
                    default:
                        Role patientRole = roleRepository.findByName(Role.RoleName.ROLE_PATIENT)
                                .orElseThrow(() -> new RuntimeException("Role not found"));
                        roles.add(patientRole);
                }
            });
        }

        user.setRoles(roles);
        userRepository.save(user);

        return new MessageResponse("User registered successfully");
    }

    // -------------------- LOGIN --------------------
    public JwtResponse authenticateUser(LoginRequest loginRequest) {
        String loginId = loginRequest.getUsername(); // can be username or email

        // Try username first, then email
        Optional<User> userOpt = userRepository.findByUsername(loginId);
        if (userOpt.isEmpty()) {
            userOpt = userRepository.findByEmail(loginId);
        }

        User user = userOpt.orElseThrow(() -> new RuntimeException("User not found"));

        // Authenticate using actual username (not email)
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        user.getUsername(), // must use username for Spring Security
                        loginRequest.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = tokenProvider.generateToken(authentication);

        return new JwtResponse(
                jwt,
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRoles()
        );
    }
}

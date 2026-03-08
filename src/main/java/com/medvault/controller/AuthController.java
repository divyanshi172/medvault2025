package com.medvault.controller;

import com.medvault.dto.LoginRequest;
import com.medvault.dto.LoginResponse;
import com.medvault.dto.MessageResponse;
import com.medvault.dto.SignupRequest;
import com.medvault.model.User;
import com.medvault.repository.UserRepository; // ✅ Import this
import com.medvault.security.JwtTokenProvider;
import com.medvault.security.UserPrincipal;
import com.medvault.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    // ✅ Inject UserRepository so we can fetch the name
    private final UserRepository userRepository; 
    private final AuthService authService;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            log.info("Authentication attempt for user: {}", loginRequest.getUsername());

            // 1. Authenticate
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsername(),
                            loginRequest.getPassword()
                    )
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);
            String token = jwtTokenProvider.generateToken(authentication);
            
            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();

            // 2. ✅ Recover the ROLES (This was missing in your snippet)
            List<String> roles = userPrincipal.getAuthorities().stream()
                    .map(item -> item.getAuthority())
                    .collect(Collectors.toList());

            // 3. ✅ Fetch the User Entity to get First/Last Name
            User user = userRepository.findByUsername(userPrincipal.getUsername()).orElse(null);

            // 4. ✅ Send the Response with Names
            LoginResponse response = new LoginResponse(
                 userPrincipal.getId(),
                 userPrincipal.getUsername(),
                 user != null ? user.getFirstName() : "", // First Name
                 user != null ? user.getLastName() : "",  // Last Name
                 token,
                 roles
            );

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Authentication failed: {}", e.getMessage());
            return ResponseEntity.status(401).body(new MessageResponse("Invalid username or password"));
        }
    }

    @PostMapping("/signup")
    public ResponseEntity<?> registerUser(@Valid @RequestBody SignupRequest signupRequest) {
        try {
            // ✅ FIX: Check if roles were sent from Frontend
            if (signupRequest.getRoles() == null || signupRequest.getRoles().isEmpty()) {
                // Only default to PATIENT if no role was provided
                Set<String> roles = new HashSet<>();
                roles.add("PATIENT");
                signupRequest.setRoles(roles);
            }
            // If signupRequest.getRoles() contained "DOCTOR", it is now preserved!

            MessageResponse response = authService.registerUser(signupRequest);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }
    
    @PostMapping("/doctor-signup")
    public ResponseEntity<?> registerDoctor(@Valid @RequestBody SignupRequest signupRequest) {
        try {
            Set<String> roles = new HashSet<>();
            roles.add("DOCTOR");
            signupRequest.setRoles(roles);

            MessageResponse response = authService.registerUser(signupRequest);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }
}
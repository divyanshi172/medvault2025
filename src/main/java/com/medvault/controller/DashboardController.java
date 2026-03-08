// File: src/main/java/com/medvault/controller/DashboardController.java
package com.medvault.controller;

import com.medvault.dto.DashboardDto;
import com.medvault.security.UserPrincipal;
import com.medvault.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<DashboardDto> getDashboardData(@AuthenticationPrincipal UserPrincipal currentUser) {
        DashboardDto dashboardData = dashboardService.getDashboardData(currentUser.getId());
        return ResponseEntity.ok(dashboardData);
    }
}
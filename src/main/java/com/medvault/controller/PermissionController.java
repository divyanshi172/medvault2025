// In src/main/java/com/medvault/controller/PermissionController.java
package com.medvault.controller;

import com.medvault.security.UserPrincipal;
import com.medvault.service.PermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/permissions")
public class PermissionController {

    @Autowired
    private PermissionService permissionService;

    @PostMapping("/request/{patientId}")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<?> requestAccess(@PathVariable Long patientId, @AuthenticationPrincipal UserPrincipal currentDoctor) {
        permissionService.requestAccess(currentDoctor.getId(), patientId);
        return ResponseEntity.ok("Access request has been sent to the patient.");
    }

    @GetMapping("/pending")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<?> getPendingRequests(@AuthenticationPrincipal UserPrincipal currentPatient) {
        return ResponseEntity.ok(permissionService.getPendingRequestsForPatient(currentPatient.getId()));
    }

    @PostMapping("/approve/{permissionId}")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<?> approveRequest(@PathVariable Long permissionId, @AuthenticationPrincipal UserPrincipal currentPatient) {
        permissionService.approveRequest(permissionId, currentPatient.getId());
        return ResponseEntity.ok("Access has been granted.");
    }
}
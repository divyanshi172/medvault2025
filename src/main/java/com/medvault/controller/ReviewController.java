package com.medvault.controller;

import com.medvault.dto.CreateReviewRequest;
import com.medvault.dto.DoctorReviewDto;
import com.medvault.dto.ReviewDto;
import com.medvault.security.UserPrincipal;
import com.medvault.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<ReviewDto> createReview(@RequestBody CreateReviewRequest request, @AuthenticationPrincipal UserPrincipal principal) {
        ReviewDto createdReview = reviewService.createReview(principal.getId(), request);
        return ResponseEntity.ok(createdReview);
    }

    // This now correctly expects and returns List<DoctorReviewDto>
    @GetMapping("/doctor/my-reviews")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<List<DoctorReviewDto>> getDoctorReviews(@AuthenticationPrincipal UserPrincipal principal) {
        List<DoctorReviewDto> reviews = reviewService.getReviewsForDoctor(principal.getId());
        return ResponseEntity.ok(reviews);
    }
    
    // This correctly expects and returns List<ReviewDto>
    @GetMapping("/my-reviews")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<List<ReviewDto>> getMyReviews(@AuthenticationPrincipal UserPrincipal principal) {
        List<ReviewDto> reviews = reviewService.getReviewsForPatient(principal.getId());
        return ResponseEntity.ok(reviews);
    }
}
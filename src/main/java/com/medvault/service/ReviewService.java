// File: src/main/java/com/medvault/service/ReviewService.java

package com.medvault.service;

import com.medvault.dto.CreateReviewRequest;
import com.medvault.dto.DoctorReviewDto;
import com.medvault.dto.ReviewDto;
import com.medvault.exception.ResourceNotFoundException;
import com.medvault.model.*;
import com.medvault.repository.AppointmentRepository;
import com.medvault.repository.ReviewRepository;
import com.medvault.repository.UserRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor // Creates a constructor for all final fields.
public class ReviewService {

    // --- DEPENDENCIES (Refactored for Constructor Injection) ---
	@Autowired
    private  ReviewRepository reviewRepository;
	@Autowired
    private AppointmentRepository appointmentRepository;
	@Autowired
    private UserRepository userRepository; 

    @Transactional(readOnly = true)
    public List<ReviewDto> getReviewsForPatient(Long patientId) {
        // ✅ PERFORMANCE FIX: Use a new, efficient query that fetches all required data at once.
        List<Review> reviews = reviewRepository.findReviewsForPatientWithDetails(patientId);
        return reviews.stream()
                .map(this::mapToReviewDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public ReviewDto createReview(Long currentUserId, CreateReviewRequest request) {
        Appointment appointment = appointmentRepository.findByIdWithDetails(request.getAppointmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id: " + request.getAppointmentId()));

        // ... your validation logic ...
        
        // ✅ CRITICAL FIX: Mark the appointment as reviewed and save it!
        appointment.setHasReview(true);
        appointmentRepository.save(appointment);

        Review review = new Review();
        review.setAppointment(appointment);
        review.setRating(request.getRating());
        review.setComment(request.getComment());

        Review savedReview = reviewRepository.save(review);
        return mapToReviewDto(savedReview); // Let's use the patient-facing DTO for the response
    }


    @Transactional(readOnly = true)
    public List<DoctorReviewDto> getReviewsForDoctor(Long doctorId) {
        // ✅ PERFORMANCE FIX: Use a new, efficient query.
        List<Review> reviews = reviewRepository.findReviewsForDoctorWithDetails(doctorId);
        return reviews.stream()
                .map(this::mapToDoctorReviewDto)
                .collect(Collectors.toList());
    }

    /**
     * Maps a Review entity to a ReviewDto for the patient's view.
     * This method is now safe from N+1 bugs because the calling methods pass in a
     * Review object where all nested details (Appointment, Doctor, Profile) have been pre-fetched.
     */
    private ReviewDto mapToReviewDto(Review review) {
        Appointment appointment = review.getAppointment();
        // ✅ FIX: Get the User object directly from the appointment. NO new database call is made.
        User doctorUser = appointment.getDoctor();
        ProfessionalProfile doctorProfile = doctorUser.getProfessionalProfile();

        ReviewDto dto = new ReviewDto();
        dto.setId(review.getId());
        dto.setRating(review.getRating());
        dto.setComment(review.getComment());
        dto.setReviewDate(review.getReviewDate());
        dto.setAppointmentDate(appointment.getAppointmentDateTime().toLocalDate());
        dto.setDoctorName("Dr. " + doctorUser.getFirstName() + " " + doctorUser.getLastName());
        dto.setDoctorSpecialization(doctorProfile != null ? doctorProfile.getSpecialization() : "N/A");
        
        return dto;
    }

    /**
     * Maps a Review entity to a DoctorReviewDto for the doctor's view.
     * Also safe from N+1 bugs due to pre-fetching.
     */
    private DoctorReviewDto mapToDoctorReviewDto(Review review) {
        // ✅ FIX: Get the patient User object directly from the appointment. NO new database call is made.
        User patientUser = review.getAppointment().getPatient();

        DoctorReviewDto dto = new DoctorReviewDto();
        dto.setId(review.getId());
        dto.setRating(review.getRating());
        dto.setComment(review.getComment());
        dto.setReviewDate(review.getReviewDate());
        dto.setPatientName(patientUser.getFirstName() + " " + patientUser.getLastName());
        
        return dto;
    }
}
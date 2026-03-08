package com.medvault.repository;

import com.medvault.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    // Find all reviews written by a specific patient by traversing the relationship
    // Review -> Appointment -> Patient -> ID
   // List<Review> findByAppointment_Patient_Id(Long patientId);
    List<Review> findByAppointment_PatientId(Long patientId);
    @Query("SELECT r FROM Review r JOIN FETCH r.appointment a JOIN FETCH a.doctor d LEFT JOIN FETCH d.professionalProfile WHERE r.appointment.patient.id = :patientId ORDER BY r.reviewDate DESC")
    List<Review> findReviewsForPatientWithDetails(@Param("patientId") Long patientId);

    // ✅ ADD THIS METHOD FOR THE DOCTOR'S "REVIEWS & RATINGS" PAGE
    // Fetches reviews and all related patient info in a single query
    @Query("SELECT r FROM Review r JOIN FETCH r.appointment a JOIN FETCH a.patient p WHERE r.appointment.doctor.id = :doctorId ORDER BY r.reviewDate DESC")
    List<Review> findReviewsForDoctorWithDetails(@Param("doctorId") Long doctorId);
    // ✅ AND HERE
    // The path is now Review -> appointment -> doctorId
    List<Review> findByAppointment_DoctorId(Long doctorId);
    // Find all reviews for a specific doctor
   // List<Review> findByAppointment_Doctor_Id(Long doctorId);
    boolean existsByAppointmentId(Long appointmentId);
//    @Query("SELECT r FROM Review r JOIN FETCH r.appointment a JOIN FETCH a.doctor d LEFT JOIN FETCH d.professionalProfile WHERE a.patient.id = :patientId")
//    List<Review> findReviewsForPatientWithDetails(@Param("patientId") Long patientId);
//
//    // ✅ NEW, EFFICIENT QUERY: For the doctor's view of their reviews.
//    // Fetches Review -> Appointment -> Patient all at once.
//    @Query("SELECT r FROM Review r JOIN FETCH r.appointment a JOIN FETCH a.patient p WHERE a.doctor.id = :doctorId")
//    List<Review> findReviewsForDoctorWithDetails(@Param("doctorId") Long doctorId);
}
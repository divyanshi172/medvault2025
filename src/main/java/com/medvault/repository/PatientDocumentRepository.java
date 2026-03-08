// In src/main/java/com/medvault/repository/PatientDocumentRepository.java
package com.medvault.repository;

import com.medvault.model.PatientDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PatientDocumentRepository extends JpaRepository<PatientDocument, Long> {
    List<PatientDocument> findByPatientId(Long patientId);
    long countByPatientId(Long patientId);
}
package com.hospital.smarthospital.repository;

import com.hospital.smarthospital.entity.AiSummary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AiSummaryRepository extends JpaRepository<AiSummary, Long> {
    List<AiSummary> findByPatientIdOrderByCreatedAtDesc(Long patientId);
    List<AiSummary> findByMedicalRecordId(Long medicalRecordId);
    List<AiSummary> findByStatusOrderByCreatedAtDesc(String status);
}

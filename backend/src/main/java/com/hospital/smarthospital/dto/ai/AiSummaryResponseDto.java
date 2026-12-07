package com.hospital.smarthospital.dto.ai;

import java.time.LocalDateTime;

public class AiSummaryResponseDto {
    private Long id;
    private Long patientId;
    private String patientName;
    private String patientRegNo;
    private Long medicalRecordId;
    private String recordNumber;
    private String summaryType;
    private String originalText;
    private String generatedSummary;
    private String highlightedPoints;
    private Long reviewedByDoctorId;
    private String reviewedByDoctorName;
    private String status;
    private String engineSource;
    private LocalDateTime createdAt;

    public AiSummaryResponseDto() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }

    public String getPatientRegNo() { return patientRegNo; }
    public void setPatientRegNo(String patientRegNo) { this.patientRegNo = patientRegNo; }

    public Long getMedicalRecordId() { return medicalRecordId; }
    public void setMedicalRecordId(Long medicalRecordId) { this.medicalRecordId = medicalRecordId; }

    public String getRecordNumber() { return recordNumber; }
    public void setRecordNumber(String recordNumber) { this.recordNumber = recordNumber; }

    public String getSummaryType() { return summaryType; }
    public void setSummaryType(String summaryType) { this.summaryType = summaryType; }

    public String getOriginalText() { return originalText; }
    public void setOriginalText(String originalText) { this.originalText = originalText; }

    public String getGeneratedSummary() { return generatedSummary; }
    public void setGeneratedSummary(String generatedSummary) { this.generatedSummary = generatedSummary; }

    public String getHighlightedPoints() { return highlightedPoints; }
    public void setHighlightedPoints(String highlightedPoints) { this.highlightedPoints = highlightedPoints; }

    public Long getReviewedByDoctorId() { return reviewedByDoctorId; }
    public void setReviewedByDoctorId(Long reviewedByDoctorId) { this.reviewedByDoctorId = reviewedByDoctorId; }

    public String getReviewedByDoctorName() { return reviewedByDoctorName; }
    public void setReviewedByDoctorName(String reviewedByDoctorName) { this.reviewedByDoctorName = reviewedByDoctorName; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getEngineSource() { return engineSource; }
    public void setEngineSource(String engineSource) { this.engineSource = engineSource; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}

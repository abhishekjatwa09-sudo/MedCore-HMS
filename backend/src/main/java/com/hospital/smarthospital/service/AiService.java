package com.hospital.smarthospital.service;

import com.hospital.smarthospital.dto.ai.AiInsightsResponseDto;
import com.hospital.smarthospital.dto.ai.AiSummaryResponseDto;
import com.hospital.smarthospital.dto.ai.SmartSlotSuggestionDto;

import java.time.LocalDate;
import java.util.List;

public interface AiService {
    AiSummaryResponseDto summarizeMedicalRecord(Long medicalRecordId, String username, String clientIp);
    AiSummaryResponseDto summarizePatientHistory(Long patientId, String username, String clientIp);
    AiSummaryResponseDto reviewSummary(Long summaryId, String status, String username, String clientIp);
    List<AiSummaryResponseDto> getSummariesByPatient(Long patientId);
    List<AiSummaryResponseDto> getAllSummaries();
    AiInsightsResponseDto getHospitalAnalyticsInsights();
    SmartSlotSuggestionDto suggestAppointmentSlots(Long doctorId, LocalDate preferredDate);
}

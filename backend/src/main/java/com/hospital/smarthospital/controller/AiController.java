package com.hospital.smarthospital.controller;

import com.hospital.smarthospital.dto.ai.AiInsightsResponseDto;
import com.hospital.smarthospital.dto.ai.AiSummaryResponseDto;
import com.hospital.smarthospital.dto.ai.SmartSlotSuggestionDto;
import com.hospital.smarthospital.dto.common.ApiResponse;
import com.hospital.smarthospital.service.AiService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    @Autowired
    private AiService aiService;

    @GetMapping("/summaries")
    public ResponseEntity<ApiResponse<List<AiSummaryResponseDto>>> getAllSummaries() {
        return ResponseEntity.ok(ApiResponse.success(aiService.getAllSummaries()));
    }

    @GetMapping("/summaries/patient/{patientId}")
    public ResponseEntity<ApiResponse<List<AiSummaryResponseDto>>> getSummariesByPatient(@PathVariable Long patientId) {
        return ResponseEntity.ok(ApiResponse.success(aiService.getSummariesByPatient(patientId)));
    }

    @PostMapping("/summarize-record/{recordId}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_DOCTOR')")
    public ResponseEntity<ApiResponse<AiSummaryResponseDto>> summarizeRecord(
            @PathVariable Long recordId,
            Authentication auth,
            HttpServletRequest request) {
        AiSummaryResponseDto dto = aiService.summarizeMedicalRecord(recordId, auth.getName(), request.getRemoteAddr());
        return ResponseEntity.ok(ApiResponse.success("AI medical record summary generated (Doctor review required)", dto));
    }

    @PostMapping("/summarize-history/{patientId}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_DOCTOR')")
    public ResponseEntity<ApiResponse<AiSummaryResponseDto>> summarizePatientHistory(
            @PathVariable Long patientId,
            Authentication auth,
            HttpServletRequest request) {
        AiSummaryResponseDto dto = aiService.summarizePatientHistory(patientId, auth.getName(), request.getRemoteAddr());
        return ResponseEntity.ok(ApiResponse.success("AI patient history digest generated (Doctor review required)", dto));
    }

    @PutMapping("/summaries/{summaryId}/review")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_DOCTOR')")
    public ResponseEntity<ApiResponse<AiSummaryResponseDto>> reviewSummary(
            @PathVariable Long summaryId,
            @RequestParam String status,
            Authentication auth,
            HttpServletRequest request) {
        AiSummaryResponseDto dto = aiService.reviewSummary(summaryId, status, auth.getName(), request.getRemoteAddr());
        return ResponseEntity.ok(ApiResponse.success("AI summary marked as " + status, dto));
    }

    @GetMapping("/hospital-insights")
    public ResponseEntity<ApiResponse<AiInsightsResponseDto>> getHospitalInsights() {
        return ResponseEntity.ok(ApiResponse.success("Hospital AI analytics insights generated", aiService.getHospitalAnalyticsInsights()));
    }

    @GetMapping("/suggest-slots")
    public ResponseEntity<ApiResponse<SmartSlotSuggestionDto>> suggestSlots(
            @RequestParam Long doctorId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(ApiResponse.success("Smart appointment slots suggested", aiService.suggestAppointmentSlots(doctorId, date)));
    }
}

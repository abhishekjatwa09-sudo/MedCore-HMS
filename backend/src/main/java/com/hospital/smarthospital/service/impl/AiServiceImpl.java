package com.hospital.smarthospital.service.impl;

import com.hospital.smarthospital.dto.ai.AiInsightsResponseDto;
import com.hospital.smarthospital.dto.ai.AiSummaryResponseDto;
import com.hospital.smarthospital.dto.ai.SmartSlotSuggestionDto;
import com.hospital.smarthospital.dto.appointment.SlotDto;
import com.hospital.smarthospital.dto.dashboard.ChartDataDto;
import com.hospital.smarthospital.dto.dashboard.DashboardStatsDto;
import com.hospital.smarthospital.entity.*;
import com.hospital.smarthospital.exception.BadRequestException;
import com.hospital.smarthospital.exception.ResourceNotFoundException;
import com.hospital.smarthospital.repository.*;
import com.hospital.smarthospital.service.AiService;
import com.hospital.smarthospital.service.AppointmentService;
import com.hospital.smarthospital.service.AuditLogService;
import com.hospital.smarthospital.service.DashboardService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AiServiceImpl implements AiService {

    private static final Logger logger = LoggerFactory.getLogger(AiServiceImpl.class);

    @Value("${ai.service.url:http://localhost:8000}")
    private String aiServiceUrl;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private AiSummaryRepository aiSummaryRepository;

    @Autowired
    private MedicalRecordRepository medicalRecordRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DashboardService dashboardService;

    @Autowired
    private AppointmentService appointmentService;

    @Autowired
    private AuditLogService auditLogService;

    @Override
    @Transactional
    @SuppressWarnings("unchecked")
    public AiSummaryResponseDto summarizeMedicalRecord(Long medicalRecordId, String username, String clientIp) {
        MedicalRecord record = medicalRecordRepository.findById(medicalRecordId)
                .orElseThrow(() -> new ResourceNotFoundException("Medical record not found with id: " + medicalRecordId));
        Patient patient = record.getPatient();

        String originalText = String.format(
                "Visit Date: %s | Age: %d | Gender: %s | Allergies: %s | Symptoms: %s | Diagnosis: %s | Treatment Notes: %s | Follow-up: %s",
                record.getVisitDate(),
                patient.getAge(),
                patient.getGender(),
                safe(patient.getAllergies(), "None recorded"),
                safe(record.getSymptoms(), "Not recorded"),
                safe(record.getDiagnosis(), "Not recorded"),
                safe(record.getTreatmentNotes(), "Not recorded"),
                safe(record.getFollowUpRecommendations(), "None recorded")
        );

        String generatedSummary;
        String highlightedPoints;
        String engineSource = "FASTAPI_AI_SERVICE";

        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("age", patient.getAge());
            payload.put("gender", patient.getGender());
            payload.put("allergies", safe(patient.getAllergies(), "None recorded"));
            payload.put("visit_date", record.getVisitDate().toString());
            payload.put("symptoms", safe(record.getSymptoms(), ""));
            payload.put("diagnosis", safe(record.getDiagnosis(), ""));
            payload.put("treatment_notes", safe(record.getTreatmentNotes(), ""));
            payload.put("follow_up", safe(record.getFollowUpRecommendations(), ""));

            ResponseEntity<Map> response = restTemplate.postForEntity(
                    aiServiceUrl + "/api/ai/summarize-record", payload, Map.class);
            Map<String, Object> body = response.getBody();
            if (body != null && body.get("summary") != null) {
                generatedSummary = String.valueOf(body.get("summary"));
                highlightedPoints = body.get("highlights") != null ? String.valueOf(body.get("highlights")) : "";
            } else {
                throw new RuntimeException("Empty response from AI service");
            }
        } catch (Exception ex) {
            logger.warn("FastAPI AI service unavailable ({}), using local deterministic clinical summarizer.", ex.getMessage());
            engineSource = "LOCAL_FALLBACK";
            generatedSummary = String.format(
                    "[AI-Assisted Extractive Summary — Pending Doctor Review] %d-year-old %s visited on %s. " +
                    "Recorded Diagnosis: %s. Reported Symptoms: %s. Treatment Plan: %s. Follow-up: %s.",
                    patient.getAge(), patient.getGender().toLowerCase(), record.getVisitDate(),
                    safe(record.getDiagnosis(), "Not specified"),
                    safe(record.getSymptoms(), "Not specified"),
                    safe(record.getTreatmentNotes(), "Not specified"),
                    safe(record.getFollowUpRecommendations(), "None specified")
            );
            highlightedPoints = String.join("\n",
                    "• Diagnosis: " + safe(record.getDiagnosis(), "Not recorded"),
                    "• Allergies Flag: " + safe(patient.getAllergies(), "None recorded"),
                    "• Blood Group: " + safe(patient.getBloodGroup(), "Not recorded"),
                    "• Follow-up: " + safe(record.getFollowUpRecommendations(), "None recorded")
            );
        }

        AiSummary aiSummary = new AiSummary();
        aiSummary.setPatient(patient);
        aiSummary.setMedicalRecord(record);
        aiSummary.setSummaryType("RECORD_SUMMARY");
        aiSummary.setOriginalText(originalText);
        aiSummary.setGeneratedSummary(generatedSummary);
        aiSummary.setHighlightedPoints(highlightedPoints);
        aiSummary.setStatus("PENDING_REVIEW");

        AiSummary saved = aiSummaryRepository.save(aiSummary);

        auditLogService.logAction(null, username, "DOCTOR", "GENERATE_AI_SUMMARY", "AI_ANALYTICS",
                record.getRecordNumber(), "Generated AI summary (" + engineSource + ") pending doctor approval", clientIp);

        AiSummaryResponseDto dto = mapToDto(saved);
        dto.setEngineSource(engineSource);
        return dto;
    }

    @Override
    @Transactional
    @SuppressWarnings("unchecked")
    public AiSummaryResponseDto summarizePatientHistory(Long patientId, String username, String clientIp) {
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id: " + patientId));

        List<MedicalRecord> records = medicalRecordRepository.findByPatientIdOrderByVisitDateDesc(patientId);

        StringBuilder originalBuilder = new StringBuilder();
        originalBuilder.append(String.format("Demographics: Age %d, Gender %s, Blood Group %s. Allergies: %s. Recorded Chronic History: %s.\n",
                patient.getAge(), patient.getGender(), safe(patient.getBloodGroup(), "Unknown"),
                safe(patient.getAllergies(), "None recorded"),
                safe(patient.getMedicalHistory(), "None recorded")));

        List<Map<String, String>> visitPayload = new ArrayList<>();
        for (MedicalRecord r : records) {
            originalBuilder.append(String.format("Visit [%s] (%s): Symptoms=%s | Diagnosis=%s | Notes=%s\n",
                    r.getVisitDate(), r.getDoctor().getFullName(), r.getSymptoms(), r.getDiagnosis(), safe(r.getTreatmentNotes(), "")));
            Map<String, String> v = new HashMap<>();
            v.put("visit_date", r.getVisitDate().toString());
            v.put("doctor", r.getDoctor().getFullName());
            v.put("symptoms", safe(r.getSymptoms(), ""));
            v.put("diagnosis", safe(r.getDiagnosis(), ""));
            v.put("treatment", safe(r.getTreatmentNotes(), ""));
            visitPayload.add(v);
        }

        String generatedSummary;
        String highlightedPoints;
        String engineSource = "FASTAPI_AI_SERVICE";

        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("age", patient.getAge());
            payload.put("gender", patient.getGender());
            payload.put("blood_group", safe(patient.getBloodGroup(), "Not recorded"));
            payload.put("allergies", safe(patient.getAllergies(), "None recorded"));
            payload.put("medical_history", safe(patient.getMedicalHistory(), "None recorded"));
            payload.put("visits", visitPayload);

            ResponseEntity<Map> response = restTemplate.postForEntity(
                    aiServiceUrl + "/api/ai/summarize-history", payload, Map.class);
            Map<String, Object> body = response.getBody();
            if (body != null && body.get("summary") != null) {
                generatedSummary = String.valueOf(body.get("summary"));
                highlightedPoints = body.get("highlights") != null ? String.valueOf(body.get("highlights")) : "";
            } else {
                throw new RuntimeException("Empty response from AI service");
            }
        } catch (Exception ex) {
            logger.warn("FastAPI AI service unavailable ({}), using local patient history organizer.", ex.getMessage());
            engineSource = "LOCAL_FALLBACK";
            String diagnoses = records.isEmpty() ? "No prior clinical visits recorded."
                    : records.stream().map(r -> r.getVisitDate() + ": " + r.getDiagnosis()).collect(Collectors.joining("; "));
            generatedSummary = String.format(
                    "Chronological History Digest (%d recorded visits) for %d-year-old %s. " +
                    "Recorded Baseline History: %s. Visit Diagnoses Timeline: %s. " +
                    "(Note: Summary strictly reflects recorded DBMS entries; no clinical assumptions added.)",
                    records.size(), patient.getAge(), patient.getGender().toLowerCase(),
                    safe(patient.getMedicalHistory(), "None recorded"), diagnoses
            );
            highlightedPoints = String.join("\n",
                    "• Allergies: " + safe(patient.getAllergies(), "None recorded"),
                    "• Baseline Conditions: " + safe(patient.getMedicalHistory(), "None recorded"),
                    "• Blood Group: " + safe(patient.getBloodGroup(), "Not recorded"),
                    "• Total Visits Analyzed: " + records.size()
            );
        }

        AiSummary aiSummary = new AiSummary();
        aiSummary.setPatient(patient);
        aiSummary.setSummaryType("HISTORY_DIGEST");
        aiSummary.setOriginalText(originalBuilder.toString());
        aiSummary.setGeneratedSummary(generatedSummary);
        aiSummary.setHighlightedPoints(highlightedPoints);
        aiSummary.setStatus("PENDING_REVIEW");

        AiSummary saved = aiSummaryRepository.save(aiSummary);

        auditLogService.logAction(null, username, "DOCTOR", "GENERATE_HISTORY_SUMMARY", "AI_ANALYTICS",
                patient.getPatientRegNo(), "Generated chronological patient history digest (" + engineSource + ")", clientIp);

        AiSummaryResponseDto dto = mapToDto(saved);
        dto.setEngineSource(engineSource);
        return dto;
    }

    @Override
    @Transactional
    public AiSummaryResponseDto reviewSummary(Long summaryId, String status, String username, String clientIp) {
        AiSummary summary = aiSummaryRepository.findById(summaryId)
                .orElseThrow(() -> new ResourceNotFoundException("AI Summary not found with id: " + summaryId));

        String upper = status.toUpperCase();
        if (!"APPROVED".equals(upper) && !"REJECTED".equals(upper)) {
            throw new BadRequestException("Invalid review status. Must be APPROVED or REJECTED.");
        }

        summary.setStatus(upper);
        User reviewerUser = userRepository.findByUsername(username).orElse(null);
        if (reviewerUser != null) {
            doctorRepository.findByUserId(reviewerUser.getId()).ifPresent(summary::setReviewedByDoctor);
        }

        AiSummary updated = aiSummaryRepository.save(summary);

        auditLogService.logAction(null, username, "DOCTOR", "REVIEW_AI_SUMMARY", "AI_ANALYTICS",
                "AI_SUM_" + summaryId, "Doctor marked AI summary as " + upper, clientIp);

        return mapToDto(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AiSummaryResponseDto> getSummariesByPatient(Long patientId) {
        return aiSummaryRepository.findByPatientIdOrderByCreatedAtDesc(patientId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AiSummaryResponseDto> getAllSummaries() {
        return aiSummaryRepository.findAll().stream()
                .sorted(Comparator.comparing(AiSummary::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    @SuppressWarnings("unchecked")
    public AiInsightsResponseDto getHospitalAnalyticsInsights() {
        DashboardStatsDto stats = dashboardService.getDashboardStats();
        ChartDataDto charts = dashboardService.getDashboardCharts();

        Map<String, Object> snapshot = new LinkedHashMap<>();
        snapshot.put("totalPatients", stats.getTotalPatients());
        snapshot.put("totalDoctors", stats.getTotalDoctors());
        snapshot.put("totalDepartments", stats.getTotalDepartments());
        snapshot.put("totalAppointments", stats.getTotalAppointments());
        snapshot.put("completedAppointments", stats.getCompletedAppointments());
        snapshot.put("pendingAppointments", stats.getPendingAppointments());
        snapshot.put("totalRevenue", stats.getTotalRevenue());
        snapshot.put("pendingPayments", stats.getPendingPayments());

        Map<String, Long> deptLoad = new LinkedHashMap<>();
        List<String> dLabels = charts.getDepartmentAppointmentsLabels();
        List<Long> dData = charts.getDepartmentAppointmentsData();
        if (dLabels != null && dData != null) {
            for (int i = 0; i < Math.min(dLabels.size(), dData.size()); i++) {
                deptLoad.put(dLabels.get(i), dData.get(i));
            }
        }

        AiInsightsResponseDto result = new AiInsightsResponseDto();
        result.setMetricsSnapshot(snapshot);

        try {
            Map<String, Object> payload = new HashMap<>(snapshot);
            payload.put("departmentWorkload", deptLoad);

            ResponseEntity<Map> response = restTemplate.postForEntity(
                    aiServiceUrl + "/api/ai/hospital-insights", payload, Map.class);
            Map<String, Object> body = response.getBody();
            if (body != null && body.get("overview") != null) {
                result.setEngineSource("FASTAPI_AI_SERVICE");
                result.setOverview(String.valueOf(body.get("overview")));
                result.setTrends((List<String>) body.getOrDefault("trends", List.of()));
                result.setDepartmentWorkloadInsights((List<String>) body.getOrDefault("departmentWorkloadInsights", List.of()));
                result.setManagementRecommendations((List<String>) body.getOrDefault("managementRecommendations", List.of()));
                return result;
            }
        } catch (Exception ex) {
            logger.warn("FastAPI AI service unavailable for insights ({}), using local analytical engine.", ex.getMessage());
        }

        result.setEngineSource("LOCAL_FALLBACK");
        double completionRate = stats.getTotalAppointments() > 0
                ? (stats.getCompletedAppointments() * 100.0) / stats.getTotalAppointments() : 0.0;

        result.setOverview(String.format(
                "Hospital currently manages %d registered patients across %d departments with %d active doctors. " +
                "Appointment completion rate stands at %.1f%% (%d completed out of %d total).",
                stats.getTotalPatients(), stats.getTotalDepartments(), stats.getTotalDoctors(),
                completionRate, stats.getCompletedAppointments(), stats.getTotalAppointments()));

        List<String> trends = new ArrayList<>();
        trends.add(String.format("Total collected revenue is Rs. %s with Rs. %s pending receivable.",
                stats.getTotalRevenue(), stats.getPendingPayments()));
        trends.add(String.format("Currently %d appointments are in PENDING status awaiting confirmation or consultation.",
                stats.getPendingAppointments()));
        result.setTrends(trends);

        List<String> deptInsights = new ArrayList<>();
        if (!deptLoad.isEmpty()) {
            String topDept = deptLoad.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse("N/A");
            long topCount = deptLoad.getOrDefault(topDept, 0L);
            deptInsights.add("Highest outpatient demand observed in " + topDept + " (" + topCount + " appointments).");
            deptLoad.forEach((dept, cnt) -> deptInsights.add(dept + ": " + cnt + " recorded appointment(s)."));
        } else {
            deptInsights.add("No department appointment distribution recorded yet.");
        }
        result.setDepartmentWorkloadInsights(deptInsights);

        List<String> recs = new ArrayList<>();
        if (stats.getPendingPayments().doubleValue() > 0) {
            recs.add("Follow up on Rs. " + stats.getPendingPayments() + " in pending/partial patient balances via Billing Desk.");
        }
        if (stats.getPendingAppointments() > 0) {
            recs.add("Review and confirm pending appointments to reduce front-desk queue congestion.");
        }
        recs.add("Monitor high-load departments and adjust doctor availability slots dynamically.");
        result.setManagementRecommendations(recs);

        return result;
    }

    @Override
    @Transactional(readOnly = true)
    @SuppressWarnings("unchecked")
    public SmartSlotSuggestionDto suggestAppointmentSlots(Long doctorId, LocalDate preferredDate) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + doctorId));

        LocalDate targetDate = preferredDate != null ? preferredDate : LocalDate.now();
        List<SlotDto> slots = appointmentService.getAvailableSlots(doctorId, targetDate);
        List<SlotDto> openSlots = slots.stream().filter(SlotDto::isAvailable).collect(Collectors.toList());

        // If preferred date has no open slots, search next 7 days
        if (openSlots.isEmpty()) {
            for (int i = 1; i <= 7; i++) {
                LocalDate nextDate = targetDate.plusDays(i);
                List<SlotDto> candidate = appointmentService.getAvailableSlots(doctorId, nextDate).stream()
                        .filter(SlotDto::isAvailable).collect(Collectors.toList());
                if (!candidate.isEmpty()) {
                    targetDate = nextDate;
                    openSlots = candidate;
                    break;
                }
            }
        }

        SmartSlotSuggestionDto dto = new SmartSlotSuggestionDto();
        dto.setDoctorId(doctor.getId());
        dto.setDoctorName(doctor.getFullName());
        dto.setDepartmentName(doctor.getDepartment().getName());
        dto.setSuggestedDate(targetDate);

        List<SlotDto> topSlots = openSlots.stream().limit(4).collect(Collectors.toList());
        dto.setRecommendedSlots(topSlots);

        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("doctor_name", doctor.getFullName());
            payload.put("department", doctor.getDepartment().getName());
            payload.put("date", targetDate.toString());
            payload.put("open_slots", topSlots.stream().map(SlotDto::getFormattedTime).collect(Collectors.toList()));

            ResponseEntity<Map> response = restTemplate.postForEntity(
                    aiServiceUrl + "/api/ai/suggest-slots", payload, Map.class);
            Map<String, Object> body = response.getBody();
            if (body != null && body.get("reasoning") != null) {
                dto.setEngineSource("FASTAPI_AI_SERVICE");
                dto.setReasoning(String.valueOf(body.get("reasoning")));
                return dto;
            }
        } catch (Exception ex) {
            logger.warn("FastAPI AI service unavailable for slot suggestion ({}), using local schedule assistant.", ex.getMessage());
        }

        dto.setEngineSource("LOCAL_FALLBACK");
        if (topSlots.isEmpty()) {
            dto.setReasoning("No open slots found for " + doctor.getFullName() + " in the next 7 days. Please check doctor schedule.");
        } else {
            dto.setReasoning(String.format(
                    "Recommended %d earliest non-conflicting slots for %s (%s) on %s based on active availability rules. " +
                    "Final booking remains enforced by backend conflict validation.",
                    topSlots.size(), doctor.getFullName(), doctor.getDepartment().getName(), targetDate
            ));
        }

        return dto;
    }

    private AiSummaryResponseDto mapToDto(AiSummary s) {
        AiSummaryResponseDto dto = new AiSummaryResponseDto();
        dto.setId(s.getId());
        dto.setPatientId(s.getPatient().getId());
        dto.setPatientName(s.getPatient().getFullName());
        dto.setPatientRegNo(s.getPatient().getPatientRegNo());
        if (s.getMedicalRecord() != null) {
            dto.setMedicalRecordId(s.getMedicalRecord().getId());
            dto.setRecordNumber(s.getMedicalRecord().getRecordNumber());
        }
        dto.setSummaryType(s.getSummaryType());
        dto.setOriginalText(s.getOriginalText());
        dto.setGeneratedSummary(s.getGeneratedSummary());
        dto.setHighlightedPoints(s.getHighlightedPoints());
        if (s.getReviewedByDoctor() != null) {
            dto.setReviewedByDoctorId(s.getReviewedByDoctor().getId());
            dto.setReviewedByDoctorName(s.getReviewedByDoctor().getFullName());
        }
        dto.setStatus(s.getStatus());
        dto.setCreatedAt(s.getCreatedAt());
        return dto;
    }

    private String safe(String val, String fallback) {
        return (val != null && !val.isBlank()) ? val : fallback;
    }
}

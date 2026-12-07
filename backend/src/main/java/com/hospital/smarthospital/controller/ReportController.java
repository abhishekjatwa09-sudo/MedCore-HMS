package com.hospital.smarthospital.controller;

import com.hospital.smarthospital.dto.common.ApiResponse;
import com.hospital.smarthospital.dto.report.GlobalSearchDto;
import com.hospital.smarthospital.dto.report.ReportSummaryDto;
import com.hospital.smarthospital.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    @Autowired
    private ReportService reportService;

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<GlobalSearchDto>> globalSearch(@RequestParam String query) {
        return ResponseEntity.ok(ApiResponse.success("Search results retrieved", reportService.globalSearch(query)));
    }

    @GetMapping("/patients")
    public ResponseEntity<ApiResponse<ReportSummaryDto>> patientRegistrationReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(ApiResponse.success(reportService.getPatientRegistrationReport(startDate, endDate)));
    }

    @GetMapping("/appointments")
    public ResponseEntity<ApiResponse<ReportSummaryDto>> appointmentReport(
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) Long doctorId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(ApiResponse.success(reportService.getAppointmentReport(departmentId, doctorId, status, startDate, endDate)));
    }

    @GetMapping("/departments")
    public ResponseEntity<ApiResponse<ReportSummaryDto>> departmentReport() {
        return ResponseEntity.ok(ApiResponse.success(reportService.getDepartmentReport()));
    }

    @GetMapping("/revenue")
    public ResponseEntity<ApiResponse<ReportSummaryDto>> revenueReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String paymentStatus) {
        return ResponseEntity.ok(ApiResponse.success(reportService.getRevenueReport(startDate, endDate, paymentStatus)));
    }

    @GetMapping("/pending-payments")
    public ResponseEntity<ApiResponse<ReportSummaryDto>> pendingPaymentsReport() {
        return ResponseEntity.ok(ApiResponse.success(reportService.getPendingPaymentsReport()));
    }

    @GetMapping("/patients/export")
    public ResponseEntity<byte[]> exportPatientsCsv(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        String csv = reportService.exportPatientsCsv(startDate, endDate);
        return csvResponse("patient_registrations_report.csv", csv);
    }

    @GetMapping("/appointments/export")
    public ResponseEntity<byte[]> exportAppointmentsCsv(
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) Long doctorId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        String csv = reportService.exportAppointmentsCsv(departmentId, doctorId, status, startDate, endDate);
        return csvResponse("appointments_report.csv", csv);
    }

    @GetMapping("/revenue/export")
    public ResponseEntity<byte[]> exportRevenueCsv(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String paymentStatus) {
        String csv = reportService.exportRevenueCsv(startDate, endDate, paymentStatus);
        return csvResponse("revenue_report.csv", csv);
    }

    private ResponseEntity<byte[]> csvResponse(String filename, String content) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(content.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }
}

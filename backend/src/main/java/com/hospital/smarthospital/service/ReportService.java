package com.hospital.smarthospital.service;

import com.hospital.smarthospital.dto.report.GlobalSearchDto;
import com.hospital.smarthospital.dto.report.ReportSummaryDto;

import java.time.LocalDate;

public interface ReportService {
    GlobalSearchDto globalSearch(String query);
    ReportSummaryDto getPatientRegistrationReport(LocalDate startDate, LocalDate endDate);
    ReportSummaryDto getAppointmentReport(Long departmentId, Long doctorId, String status, LocalDate startDate, LocalDate endDate);
    ReportSummaryDto getDepartmentReport();
    ReportSummaryDto getRevenueReport(LocalDate startDate, LocalDate endDate, String paymentStatus);
    ReportSummaryDto getPendingPaymentsReport();
    String exportPatientsCsv(LocalDate startDate, LocalDate endDate);
    String exportAppointmentsCsv(Long departmentId, Long doctorId, String status, LocalDate startDate, LocalDate endDate);
    String exportRevenueCsv(LocalDate startDate, LocalDate endDate, String paymentStatus);
}

package com.hospital.smarthospital.service.impl;

import com.hospital.smarthospital.dto.appointment.AppointmentResponseDto;
import com.hospital.smarthospital.dto.doctor.DoctorResponseDto;
import com.hospital.smarthospital.dto.patient.PatientResponseDto;
import com.hospital.smarthospital.dto.report.GlobalSearchDto;
import com.hospital.smarthospital.dto.report.ReportSummaryDto;
import com.hospital.smarthospital.entity.Appointment;
import com.hospital.smarthospital.entity.Bill;
import com.hospital.smarthospital.entity.Department;
import com.hospital.smarthospital.entity.Patient;
import com.hospital.smarthospital.repository.*;
import com.hospital.smarthospital.service.AppointmentService;
import com.hospital.smarthospital.service.DoctorService;
import com.hospital.smarthospital.service.PatientService;
import com.hospital.smarthospital.service.ReportService;
import com.hospital.smarthospital.util.CsvExportUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReportServiceImpl implements ReportService {

    @Autowired
    private PatientService patientService;

    @Autowired
    private DoctorService doctorService;

    @Autowired
    private AppointmentService appointmentService;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private BillRepository billRepository;

    @Override
    @Transactional(readOnly = true)
    public GlobalSearchDto globalSearch(String query) {
        String q = query != null ? query.trim() : "";
        if (q.isEmpty()) {
            return new GlobalSearchDto(List.of(), List.of(), List.of());
        }
        List<PatientResponseDto> patients = patientService.searchPatients(q);
        List<DoctorResponseDto> doctors = doctorService.searchDoctors(q);
        String lowerQ = q.toLowerCase();
        List<AppointmentResponseDto> appointments = appointmentService.getAllAppointments().stream()
                .filter(a -> (a.getAppointmentNumber() != null && a.getAppointmentNumber().toLowerCase().contains(lowerQ))
                        || (a.getPatientName() != null && a.getPatientName().toLowerCase().contains(lowerQ))
                        || (a.getDoctorName() != null && a.getDoctorName().toLowerCase().contains(lowerQ))
                        || (a.getDepartmentName() != null && a.getDepartmentName().toLowerCase().contains(lowerQ))
                        || (a.getReason() != null && a.getReason().toLowerCase().contains(lowerQ)))
                .collect(Collectors.toList());

        return new GlobalSearchDto(patients, doctors, appointments);
    }

    @Override
    @Transactional(readOnly = true)
    public ReportSummaryDto getPatientRegistrationReport(LocalDate startDate, LocalDate endDate) {
        List<Patient> filtered = filterPatientsByDate(startDate, endDate);
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Patient p : filtered) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", p.getId());
            row.put("patientRegNo", p.getPatientRegNo());
            row.put("fullName", p.getFullName());
            row.put("age", p.getAge());
            row.put("gender", p.getGender());
            row.put("bloodGroup", p.getBloodGroup());
            row.put("phone", p.getPhone());
            row.put("email", p.getEmail());
            row.put("registeredDate", p.getCreatedAt() != null ? p.getCreatedAt().toLocalDate().toString() : "");
            rows.add(row);
        }
        ReportSummaryDto summary = new ReportSummaryDto();
        summary.setReportType("PATIENT_REGISTRATION");
        summary.setTotalRecords(rows.size());
        summary.setRows(rows);
        return summary;
    }

    @Override
    @Transactional(readOnly = true)
    public ReportSummaryDto getAppointmentReport(Long departmentId, Long doctorId, String status, LocalDate startDate, LocalDate endDate) {
        List<Appointment> filtered = filterAppointmentsRange(departmentId, doctorId, status, startDate, endDate);
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Appointment a : filtered) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", a.getId());
            row.put("appointmentNumber", a.getAppointmentNumber());
            row.put("patientName", a.getPatient().getFullName());
            row.put("patientRegNo", a.getPatient().getPatientRegNo());
            row.put("doctorName", a.getDoctor().getFullName());
            row.put("departmentName", a.getDepartment().getName());
            row.put("appointmentDate", a.getAppointmentDate().toString());
            row.put("appointmentTime", a.getAppointmentTime().toString());
            row.put("status", a.getStatus());
            row.put("reason", a.getReason());
            rows.add(row);
        }
        ReportSummaryDto summary = new ReportSummaryDto();
        summary.setReportType("APPOINTMENT_REPORT");
        summary.setTotalRecords(rows.size());
        summary.setRows(rows);
        return summary;
    }

    @Override
    @Transactional(readOnly = true)
    public ReportSummaryDto getDepartmentReport() {
        List<Department> departments = departmentRepository.findAll();
        List<Appointment> allAppointments = appointmentRepository.findAll();
        List<Map<String, Object>> rows = new ArrayList<>();

        for (Department d : departments) {
            long doctorCount = doctorRepository.findByDepartmentId(d.getId()).size();
            List<Appointment> deptAppts = allAppointments.stream()
                    .filter(a -> a.getDepartment().getId().equals(d.getId()))
                    .collect(Collectors.toList());
            long completed = deptAppts.stream().filter(a -> "COMPLETED".equals(a.getStatus())).count();
            long pending = deptAppts.stream().filter(a -> "PENDING".equals(a.getStatus()) || "CONFIRMED".equals(a.getStatus())).count();
            long cancelled = deptAppts.stream().filter(a -> "CANCELLED".equals(a.getStatus())).count();

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", d.getId());
            row.put("code", d.getCode());
            row.put("name", d.getName());
            row.put("headDoctorName", d.getHeadDoctorName());
            row.put("location", d.getLocation());
            row.put("doctorCount", doctorCount);
            row.put("totalAppointments", deptAppts.size());
            row.put("completedAppointments", completed);
            row.put("activeAppointments", pending);
            row.put("cancelledAppointments", cancelled);
            row.put("active", d.isActive());
            rows.add(row);
        }

        ReportSummaryDto summary = new ReportSummaryDto();
        summary.setReportType("DEPARTMENT_REPORT");
        summary.setTotalRecords(rows.size());
        summary.setRows(rows);
        return summary;
    }

    @Override
    @Transactional(readOnly = true)
    public ReportSummaryDto getRevenueReport(LocalDate startDate, LocalDate endDate, String paymentStatus) {
        String cleanStatus = (paymentStatus != null && !paymentStatus.isBlank() && !paymentStatus.equalsIgnoreCase("ALL"))
                ? paymentStatus.toUpperCase() : null;
        List<Bill> bills = billRepository.filterBills(cleanStatus, startDate, endDate);
        return buildBillingReport("REVENUE_REPORT", bills);
    }

    @Override
    @Transactional(readOnly = true)
    public ReportSummaryDto getPendingPaymentsReport() {
        List<Bill> pendingBills = billRepository.findAll().stream()
                .filter(b -> "PENDING".equals(b.getPaymentStatus()) || "PARTIALLY_PAID".equals(b.getPaymentStatus()))
                .sorted(Comparator.comparing(Bill::getBillDate).reversed())
                .collect(Collectors.toList());
        return buildBillingReport("PENDING_PAYMENTS_REPORT", pendingBills);
    }

    @Override
    @Transactional(readOnly = true)
    public String exportPatientsCsv(LocalDate startDate, LocalDate endDate) {
        List<Patient> filtered = filterPatientsByDate(startDate, endDate);
        List<String> headers = List.of("Reg No", "Full Name", "DOB", "Age", "Gender", "Blood Group", "Phone", "Email", "Allergies", "Registered Date");
        List<List<String>> rows = filtered.stream().map(p -> List.of(
                safe(p.getPatientRegNo()),
                safe(p.getFullName()),
                p.getDateOfBirth() != null ? p.getDateOfBirth().toString() : "",
                String.valueOf(p.getAge()),
                safe(p.getGender()),
                safe(p.getBloodGroup()),
                safe(p.getPhone()),
                safe(p.getEmail()),
                safe(p.getAllergies()),
                p.getCreatedAt() != null ? p.getCreatedAt().toLocalDate().toString() : ""
        )).collect(Collectors.toList());
        return CsvExportUtil.toCsv(headers, rows);
    }

    @Override
    @Transactional(readOnly = true)
    public String exportAppointmentsCsv(Long departmentId, Long doctorId, String status, LocalDate startDate, LocalDate endDate) {
        List<Appointment> filtered = filterAppointmentsRange(departmentId, doctorId, status, startDate, endDate);
        List<String> headers = List.of("Appointment No", "Patient Reg No", "Patient Name", "Doctor", "Department", "Date", "Time", "Status", "Reason");
        List<List<String>> rows = filtered.stream().map(a -> List.of(
                safe(a.getAppointmentNumber()),
                safe(a.getPatient().getPatientRegNo()),
                safe(a.getPatient().getFullName()),
                safe(a.getDoctor().getFullName()),
                safe(a.getDepartment().getName()),
                a.getAppointmentDate().toString(),
                a.getAppointmentTime().toString(),
                safe(a.getStatus()),
                safe(a.getReason())
        )).collect(Collectors.toList());
        return CsvExportUtil.toCsv(headers, rows);
    }

    @Override
    @Transactional(readOnly = true)
    public String exportRevenueCsv(LocalDate startDate, LocalDate endDate, String paymentStatus) {
        String cleanStatus = (paymentStatus != null && !paymentStatus.isBlank() && !paymentStatus.equalsIgnoreCase("ALL"))
                ? paymentStatus.toUpperCase() : null;
        List<Bill> bills = billRepository.filterBills(cleanStatus, startDate, endDate);
        List<String> headers = List.of("Bill No", "Bill Date", "Patient Reg No", "Patient Name", "Total Amount", "Paid Amount", "Remaining Balance", "Payment Status");
        List<List<String>> rows = bills.stream().map(b -> List.of(
                safe(b.getBillNumber()),
                b.getBillDate().toString(),
                safe(b.getPatient().getPatientRegNo()),
                safe(b.getPatient().getFullName()),
                b.getTotalAmount().toString(),
                b.getPaidAmount().toString(),
                b.getRemainingBalance().toString(),
                safe(b.getPaymentStatus())
        )).collect(Collectors.toList());
        return CsvExportUtil.toCsv(headers, rows);
    }

    private ReportSummaryDto buildBillingReport(String reportType, List<Bill> bills) {
        BigDecimal total = BigDecimal.ZERO;
        BigDecimal collected = BigDecimal.ZERO;
        BigDecimal pending = BigDecimal.ZERO;
        List<Map<String, Object>> rows = new ArrayList<>();

        for (Bill b : bills) {
            total = total.add(b.getTotalAmount());
            collected = collected.add(b.getPaidAmount());
            pending = pending.add(b.getRemainingBalance());

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", b.getId());
            row.put("billNumber", b.getBillNumber());
            row.put("billDate", b.getBillDate().toString());
            row.put("patientId", b.getPatient().getId());
            row.put("patientName", b.getPatient().getFullName());
            row.put("patientRegNo", b.getPatient().getPatientRegNo());
            row.put("totalAmount", b.getTotalAmount());
            row.put("paidAmount", b.getPaidAmount());
            row.put("remainingBalance", b.getRemainingBalance());
            row.put("paymentStatus", b.getPaymentStatus());
            rows.add(row);
        }

        ReportSummaryDto summary = new ReportSummaryDto();
        summary.setReportType(reportType);
        summary.setTotalRecords(rows.size());
        summary.setTotalAmount(total);
        summary.setCollectedAmount(collected);
        summary.setPendingAmount(pending);
        summary.setRows(rows);
        return summary;
    }

    private List<Patient> filterPatientsByDate(LocalDate startDate, LocalDate endDate) {
        return patientRepository.findAll().stream()
                .filter(p -> {
                    if (p.getCreatedAt() == null) return startDate == null && endDate == null;
                    LocalDate regDate = p.getCreatedAt().toLocalDate();
                    boolean afterStart = startDate == null || !regDate.isBefore(startDate);
                    boolean beforeEnd = endDate == null || !regDate.isAfter(endDate);
                    return afterStart && beforeEnd;
                })
                .collect(Collectors.toList());
    }

    private List<Appointment> filterAppointmentsRange(Long departmentId, Long doctorId, String status, LocalDate startDate, LocalDate endDate) {
        String cleanStatus = (status != null && !status.isBlank() && !status.equalsIgnoreCase("ALL"))
                ? status.toUpperCase() : null;
        return appointmentRepository.findAll().stream()
                .filter(a -> departmentId == null || a.getDepartment().getId().equals(departmentId))
                .filter(a -> doctorId == null || a.getDoctor().getId().equals(doctorId))
                .filter(a -> cleanStatus == null || a.getStatus().equalsIgnoreCase(cleanStatus))
                .filter(a -> startDate == null || !a.getAppointmentDate().isBefore(startDate))
                .filter(a -> endDate == null || !a.getAppointmentDate().isAfter(endDate))
                .sorted(Comparator.comparing(Appointment::getAppointmentDate).reversed())
                .collect(Collectors.toList());
    }

    private String safe(String val) {
        return val != null ? val : "";
    }
}

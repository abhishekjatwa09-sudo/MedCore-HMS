package com.hospital.smarthospital.service.impl;

import com.hospital.smarthospital.dto.dashboard.ChartDataDto;
import com.hospital.smarthospital.dto.dashboard.DashboardStatsDto;
import com.hospital.smarthospital.repository.*;
import com.hospital.smarthospital.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.*;

@Service
public class DashboardServiceImpl implements DashboardService {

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
    public DashboardStatsDto getDashboardStats() {
        DashboardStatsDto stats = new DashboardStatsDto();

        stats.setTotalPatients(patientRepository.count());
        stats.setTotalDoctors(doctorRepository.count());
        stats.setTotalDepartments(departmentRepository.count());
        stats.setTotalAppointments(appointmentRepository.count());

        stats.setTodayAppointments(appointmentRepository.countByAppointmentDate(LocalDate.now()));
        stats.setCompletedAppointments(appointmentRepository.countByStatus("COMPLETED"));
        stats.setPendingAppointments(appointmentRepository.countByStatus("PENDING"));

        stats.setTotalBills(billRepository.count());

        BigDecimal revenue = billRepository.getTotalCollectedRevenue();
        stats.setTotalRevenue(revenue != null ? revenue : BigDecimal.ZERO);

        BigDecimal pending = billRepository.getTotalPendingPayments();
        stats.setPendingPayments(pending != null ? pending : BigDecimal.ZERO);

        return stats;
    }

    @Override
    @Transactional(readOnly = true)
    public ChartDataDto getDashboardCharts() {
        ChartDataDto charts = new ChartDataDto();
        int currentYear = LocalDate.now().getYear();

        // 1. Department Appointments
        List<String> deptLabels = new ArrayList<>();
        List<Long> deptData = new ArrayList<>();
        List<Object[]> deptResults = appointmentRepository.countAppointmentsByDepartment();
        for (Object[] row : deptResults) {
            deptLabels.add(String.valueOf(row[0]));
            deptData.add(((Number) row[1]).longValue());
        }
        charts.setDepartmentAppointmentsLabels(deptLabels);
        charts.setDepartmentAppointmentsData(deptData);

        // 2. Doctor Appointments
        List<String> docLabels = new ArrayList<>();
        List<Long> docData = new ArrayList<>();
        List<Object[]> docResults = appointmentRepository.countAppointmentsByDoctor();
        for (Object[] row : docResults) {
            docLabels.add(String.valueOf(row[0]));
            docData.add(((Number) row[1]).longValue());
        }
        charts.setDoctorAppointmentsLabels(docLabels);
        charts.setDoctorAppointmentsData(docData);

        // 3. Payment Status Breakdown
        List<String> paymentLabels = new ArrayList<>();
        List<Long> paymentData = new ArrayList<>();
        List<Object[]> billStatusResults = billRepository.countBillsByPaymentStatus();
        for (Object[] row : billStatusResults) {
            paymentLabels.add(String.valueOf(row[0]));
            paymentData.add(((Number) row[1]).longValue());
        }
        charts.setPaymentStatusLabels(paymentLabels);
        charts.setPaymentStatusData(paymentData);

        // 4. Monthly Appointments (Jan - Dec)
        List<String> monthLabels = new ArrayList<>();
        List<Long> monthApptData = new ArrayList<>();
        Map<Integer, Long> apptMonthMap = new HashMap<>();
        for (Object[] row : appointmentRepository.countAppointmentsByMonthForYear(currentYear)) {
            apptMonthMap.put(((Number) row[0]).intValue(), ((Number) row[1]).longValue());
        }

        // 5. Monthly Revenue
        List<Double> monthRevData = new ArrayList<>();
        Map<Integer, Double> revMonthMap = new HashMap<>();
        for (Object[] row : billRepository.getMonthlyRevenueForYear(currentYear)) {
            revMonthMap.put(((Number) row[0]).intValue(), ((Number) row[1]).doubleValue());
        }

        // 6. Monthly Registrations
        List<Long> monthRegData = new ArrayList<>();

        for (int m = 1; m <= 12; m++) {
            monthLabels.add(Month.of(m).getDisplayName(TextStyle.SHORT, Locale.ENGLISH));
            monthApptData.add(apptMonthMap.getOrDefault(m, 0L));
            monthRevData.add(revMonthMap.getOrDefault(m, 0.0));
            monthRegData.add(patientRepository.countRegistrationsByMonthAndYear(m, currentYear));
        }

        charts.setMonthlyAppointmentsLabels(monthLabels);
        charts.setMonthlyAppointmentsData(monthApptData);

        charts.setMonthlyRevenueLabels(monthLabels);
        charts.setMonthlyRevenueData(monthRevData);

        charts.setMonthlyRegistrationsLabels(monthLabels);
        charts.setMonthlyRegistrationsData(monthRegData);

        return charts;
    }
}

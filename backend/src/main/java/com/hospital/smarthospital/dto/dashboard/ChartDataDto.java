package com.hospital.smarthospital.dto.dashboard;

import java.util.List;

public class ChartDataDto {
    private List<String> monthlyAppointmentsLabels;
    private List<Long> monthlyAppointmentsData;

    private List<String> departmentAppointmentsLabels;
    private List<Long> departmentAppointmentsData;

    private List<String> doctorAppointmentsLabels;
    private List<Long> doctorAppointmentsData;

    private List<String> paymentStatusLabels;
    private List<Long> paymentStatusData;

    private List<String> monthlyRevenueLabels;
    private List<Double> monthlyRevenueData;

    private List<String> monthlyRegistrationsLabels;
    private List<Long> monthlyRegistrationsData;

    public ChartDataDto() {}

    public List<String> getMonthlyAppointmentsLabels() {
        return monthlyAppointmentsLabels;
    }

    public void setMonthlyAppointmentsLabels(List<String> monthlyAppointmentsLabels) {
        this.monthlyAppointmentsLabels = monthlyAppointmentsLabels;
    }

    public List<Long> getMonthlyAppointmentsData() {
        return monthlyAppointmentsData;
    }

    public void setMonthlyAppointmentsData(List<Long> monthlyAppointmentsData) {
        this.monthlyAppointmentsData = monthlyAppointmentsData;
    }

    public List<String> getDepartmentAppointmentsLabels() {
        return departmentAppointmentsLabels;
    }

    public void setDepartmentAppointmentsLabels(List<String> departmentAppointmentsLabels) {
        this.departmentAppointmentsLabels = departmentAppointmentsLabels;
    }

    public List<Long> getDepartmentAppointmentsData() {
        return departmentAppointmentsData;
    }

    public void setDepartmentAppointmentsData(List<Long> departmentAppointmentsData) {
        this.departmentAppointmentsData = departmentAppointmentsData;
    }

    public List<String> getDoctorAppointmentsLabels() {
        return doctorAppointmentsLabels;
    }

    public void setDoctorAppointmentsLabels(List<String> doctorAppointmentsLabels) {
        this.doctorAppointmentsLabels = doctorAppointmentsLabels;
    }

    public List<Long> getDoctorAppointmentsData() {
        return doctorAppointmentsData;
    }

    public void setDoctorAppointmentsData(List<Long> doctorAppointmentsData) {
        this.doctorAppointmentsData = doctorAppointmentsData;
    }

    public List<String> getPaymentStatusLabels() {
        return paymentStatusLabels;
    }

    public void setPaymentStatusLabels(List<String> paymentStatusLabels) {
        this.paymentStatusLabels = paymentStatusLabels;
    }

    public List<Long> getPaymentStatusData() {
        return paymentStatusData;
    }

    public void setPaymentStatusData(List<Long> paymentStatusData) {
        this.paymentStatusData = paymentStatusData;
    }

    public List<String> getMonthlyRevenueLabels() {
        return monthlyRevenueLabels;
    }

    public void setMonthlyRevenueLabels(List<String> monthlyRevenueLabels) {
        this.monthlyRevenueLabels = monthlyRevenueLabels;
    }

    public List<Double> getMonthlyRevenueData() {
        return monthlyRevenueData;
    }

    public void setMonthlyRevenueData(List<Double> monthlyRevenueData) {
        this.monthlyRevenueData = monthlyRevenueData;
    }

    public List<String> getMonthlyRegistrationsLabels() {
        return monthlyRegistrationsLabels;
    }

    public void setMonthlyRegistrationsLabels(List<String> monthlyRegistrationsLabels) {
        this.monthlyRegistrationsLabels = monthlyRegistrationsLabels;
    }

    public List<Long> getMonthlyRegistrationsData() {
        return monthlyRegistrationsData;
    }

    public void setMonthlyRegistrationsData(List<Long> monthlyRegistrationsData) {
        this.monthlyRegistrationsData = monthlyRegistrationsData;
    }
}

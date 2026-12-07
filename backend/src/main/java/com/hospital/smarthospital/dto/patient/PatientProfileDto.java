package com.hospital.smarthospital.dto.patient;

import java.math.BigDecimal;
import java.util.List;

public class PatientProfileDto {
    private PatientResponseDto patient;
    private int totalAppointments;
    private int totalMedicalRecords;
    private int totalPrescriptions;
    private BigDecimal totalBilled = BigDecimal.ZERO;
    private BigDecimal totalPaid = BigDecimal.ZERO;
    private BigDecimal outstandingBalance = BigDecimal.ZERO;

    private List<?> appointments;
    private List<?> medicalRecords;
    private List<?> prescriptions;
    private List<?> bills;

    public PatientProfileDto() {}

    public PatientResponseDto getPatient() {
        return patient;
    }

    public void setPatient(PatientResponseDto patient) {
        this.patient = patient;
    }

    public int getTotalAppointments() {
        return totalAppointments;
    }

    public void setTotalAppointments(int totalAppointments) {
        this.totalAppointments = totalAppointments;
    }

    public int getTotalMedicalRecords() {
        return totalMedicalRecords;
    }

    public void setTotalMedicalRecords(int totalMedicalRecords) {
        this.totalMedicalRecords = totalMedicalRecords;
    }

    public int getTotalPrescriptions() {
        return totalPrescriptions;
    }

    public void setTotalPrescriptions(int totalPrescriptions) {
        this.totalPrescriptions = totalPrescriptions;
    }

    public BigDecimal getTotalBilled() {
        return totalBilled;
    }

    public void setTotalBilled(BigDecimal totalBilled) {
        this.totalBilled = totalBilled;
    }

    public BigDecimal getTotalPaid() {
        return totalPaid;
    }

    public void setTotalPaid(BigDecimal totalPaid) {
        this.totalPaid = totalPaid;
    }

    public BigDecimal getOutstandingBalance() {
        return outstandingBalance;
    }

    public void setOutstandingBalance(BigDecimal outstandingBalance) {
        this.outstandingBalance = outstandingBalance;
    }

    public List<?> getAppointments() {
        return appointments;
    }

    public void setAppointments(List<?> appointments) {
        this.appointments = appointments;
    }

    public List<?> getMedicalRecords() {
        return medicalRecords;
    }

    public void setMedicalRecords(List<?> medicalRecords) {
        this.medicalRecords = medicalRecords;
    }

    public List<?> getPrescriptions() {
        return prescriptions;
    }

    public void setPrescriptions(List<?> prescriptions) {
        this.prescriptions = prescriptions;
    }

    public List<?> getBills() {
        return bills;
    }

    public void setBills(List<?> bills) {
        this.bills = bills;
    }
}

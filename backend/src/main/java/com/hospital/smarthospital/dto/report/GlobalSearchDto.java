package com.hospital.smarthospital.dto.report;

import com.hospital.smarthospital.dto.appointment.AppointmentResponseDto;
import com.hospital.smarthospital.dto.doctor.DoctorResponseDto;
import com.hospital.smarthospital.dto.patient.PatientResponseDto;
import java.util.List;

public class GlobalSearchDto {
    private List<PatientResponseDto> patients;
    private List<DoctorResponseDto> doctors;
    private List<AppointmentResponseDto> appointments;

    public GlobalSearchDto() {}

    public GlobalSearchDto(List<PatientResponseDto> patients, List<DoctorResponseDto> doctors, List<AppointmentResponseDto> appointments) {
        this.patients = patients;
        this.doctors = doctors;
        this.appointments = appointments;
    }

    public List<PatientResponseDto> getPatients() {
        return patients;
    }

    public void setPatients(List<PatientResponseDto> patients) {
        this.patients = patients;
    }

    public List<DoctorResponseDto> getDoctors() {
        return doctors;
    }

    public void setDoctors(List<DoctorResponseDto> doctors) {
        this.doctors = doctors;
    }

    public List<AppointmentResponseDto> getAppointments() {
        return appointments;
    }

    public void setAppointments(List<AppointmentResponseDto> appointments) {
        this.appointments = appointments;
    }
}

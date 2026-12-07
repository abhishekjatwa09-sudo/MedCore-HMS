package com.hospital.smarthospital.service;

import com.hospital.smarthospital.dto.appointment.AppointmentRequestDto;
import com.hospital.smarthospital.dto.appointment.AppointmentResponseDto;
import com.hospital.smarthospital.dto.appointment.SlotDto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface AppointmentService {
    AppointmentResponseDto bookAppointment(AppointmentRequestDto dto, String username, String clientIp);
    AppointmentResponseDto getAppointmentById(Long id);
    List<AppointmentResponseDto> getAllAppointments();
    List<AppointmentResponseDto> filterAppointments(Long doctorId, Long departmentId, String status, LocalDate date);
    AppointmentResponseDto updateAppointmentStatus(Long id, String status, String username, String clientIp);
    AppointmentResponseDto rescheduleAppointment(Long id, LocalDate newDate, LocalTime newTime, String username, String clientIp);
    List<SlotDto> getAvailableSlots(Long doctorId, LocalDate date);
    List<AppointmentResponseDto> getAppointmentsByPatient(Long patientId);
    List<AppointmentResponseDto> getAppointmentsByDoctor(Long doctorId);
}

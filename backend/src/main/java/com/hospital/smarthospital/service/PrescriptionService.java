package com.hospital.smarthospital.service;

import com.hospital.smarthospital.dto.prescription.PrescriptionRequestDto;
import com.hospital.smarthospital.dto.prescription.PrescriptionResponseDto;

import java.util.List;

public interface PrescriptionService {
    PrescriptionResponseDto createPrescription(PrescriptionRequestDto dto, String username, String clientIp);
    PrescriptionResponseDto getPrescriptionById(Long id);
    List<PrescriptionResponseDto> getAllPrescriptions();
    List<PrescriptionResponseDto> getPrescriptionsByPatient(Long patientId);
    List<PrescriptionResponseDto> getPrescriptionsByDoctor(Long doctorId);
    List<PrescriptionResponseDto> getPrescriptionsByAppointment(Long appointmentId);
}

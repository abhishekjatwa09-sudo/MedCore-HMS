package com.hospital.smarthospital.service;

import com.hospital.smarthospital.dto.medicalrecord.MedicalRecordRequestDto;
import com.hospital.smarthospital.dto.medicalrecord.MedicalRecordResponseDto;

import java.util.List;

public interface MedicalRecordService {
    MedicalRecordResponseDto createMedicalRecord(MedicalRecordRequestDto dto, String username, String clientIp);
    MedicalRecordResponseDto getMedicalRecordById(Long id);
    MedicalRecordResponseDto getRecordByAppointmentId(Long appointmentId);
    List<MedicalRecordResponseDto> getAllMedicalRecords();
    List<MedicalRecordResponseDto> getRecordsByPatient(Long patientId);
    List<MedicalRecordResponseDto> getRecordsByDoctor(Long doctorId);
    MedicalRecordResponseDto updateMedicalRecord(Long id, MedicalRecordRequestDto dto, String username, String clientIp);
}

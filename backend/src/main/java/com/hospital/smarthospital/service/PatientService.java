package com.hospital.smarthospital.service;

import com.hospital.smarthospital.dto.patient.PatientProfileDto;
import com.hospital.smarthospital.dto.patient.PatientRequestDto;
import com.hospital.smarthospital.dto.patient.PatientResponseDto;

import java.util.List;

public interface PatientService {
    List<PatientResponseDto> getAllPatients();
    PatientResponseDto getPatientById(Long id);
    PatientResponseDto getPatientByRegNo(String regNo);
    List<PatientResponseDto> searchPatients(String query);
    PatientResponseDto createPatient(PatientRequestDto dto, String username, String clientIp);
    PatientResponseDto updatePatient(Long id, PatientRequestDto dto, String username, String clientIp);
    void deletePatient(Long id, String username, String clientIp);
    PatientProfileDto getPatientProfile(Long id);
}

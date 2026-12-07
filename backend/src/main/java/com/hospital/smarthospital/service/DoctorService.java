package com.hospital.smarthospital.service;

import com.hospital.smarthospital.dto.doctor.DoctorAvailabilityDto;
import com.hospital.smarthospital.dto.doctor.DoctorRequestDto;
import com.hospital.smarthospital.dto.doctor.DoctorResponseDto;

import java.util.List;

public interface DoctorService {
    List<DoctorResponseDto> getAllDoctors();
    List<DoctorResponseDto> getActiveDoctors();
    List<DoctorResponseDto> getDoctorsByDepartment(Long departmentId);
    DoctorResponseDto getDoctorById(Long id);
    DoctorResponseDto getDoctorByUserId(Long userId);
    List<DoctorResponseDto> searchDoctors(String query);
    DoctorResponseDto createDoctor(DoctorRequestDto dto, String username, String clientIp);
    DoctorResponseDto updateDoctor(Long id, DoctorRequestDto dto, String username, String clientIp);
    void toggleDoctorStatus(Long id, String username, String clientIp);

    // Availability schedules
    List<DoctorAvailabilityDto> getDoctorAvailabilities(Long doctorId);
    DoctorAvailabilityDto addDoctorAvailability(Long doctorId, DoctorAvailabilityDto dto, String username, String clientIp);
    void deleteDoctorAvailability(Long availabilityId, String username, String clientIp);
}

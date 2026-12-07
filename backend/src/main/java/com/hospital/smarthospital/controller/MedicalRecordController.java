package com.hospital.smarthospital.controller;

import com.hospital.smarthospital.dto.common.ApiResponse;
import com.hospital.smarthospital.dto.medicalrecord.MedicalRecordRequestDto;
import com.hospital.smarthospital.dto.medicalrecord.MedicalRecordResponseDto;
import com.hospital.smarthospital.service.MedicalRecordService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/medical-records")
public class MedicalRecordController {

    @Autowired
    private MedicalRecordService medicalRecordService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<MedicalRecordResponseDto>>> getAllMedicalRecords() {
        return ResponseEntity.ok(ApiResponse.success(medicalRecordService.getAllMedicalRecords()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MedicalRecordResponseDto>> getMedicalRecordById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(medicalRecordService.getMedicalRecordById(id)));
    }

    @GetMapping("/appointment/{appointmentId}")
    public ResponseEntity<ApiResponse<MedicalRecordResponseDto>> getRecordByAppointmentId(@PathVariable Long appointmentId) {
        return ResponseEntity.ok(ApiResponse.success(medicalRecordService.getRecordByAppointmentId(appointmentId)));
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<ApiResponse<List<MedicalRecordResponseDto>>> getRecordsByPatient(@PathVariable Long patientId) {
        return ResponseEntity.ok(ApiResponse.success(medicalRecordService.getRecordsByPatient(patientId)));
    }

    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<ApiResponse<List<MedicalRecordResponseDto>>> getRecordsByDoctor(@PathVariable Long doctorId) {
        return ResponseEntity.ok(ApiResponse.success(medicalRecordService.getRecordsByDoctor(doctorId)));
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_DOCTOR')")
    public ResponseEntity<ApiResponse<MedicalRecordResponseDto>> createMedicalRecord(
            @Valid @RequestBody MedicalRecordRequestDto dto,
            Authentication auth,
            HttpServletRequest request) {
        String username = auth.getName();
        String clientIp = request.getRemoteAddr();
        MedicalRecordResponseDto created = medicalRecordService.createMedicalRecord(dto, username, clientIp);
        return new ResponseEntity<>(ApiResponse.success("Medical record created successfully", created), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_DOCTOR')")
    public ResponseEntity<ApiResponse<MedicalRecordResponseDto>> updateMedicalRecord(
            @PathVariable Long id,
            @Valid @RequestBody MedicalRecordRequestDto dto,
            Authentication auth,
            HttpServletRequest request) {
        String username = auth.getName();
        String clientIp = request.getRemoteAddr();
        MedicalRecordResponseDto updated = medicalRecordService.updateMedicalRecord(id, dto, username, clientIp);
        return ResponseEntity.ok(ApiResponse.success("Medical record updated successfully", updated));
    }
}

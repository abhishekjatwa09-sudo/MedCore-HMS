package com.hospital.smarthospital.controller;

import com.hospital.smarthospital.dto.common.ApiResponse;
import com.hospital.smarthospital.dto.prescription.PrescriptionRequestDto;
import com.hospital.smarthospital.dto.prescription.PrescriptionResponseDto;
import com.hospital.smarthospital.service.PrescriptionService;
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
@RequestMapping("/api/prescriptions")
public class PrescriptionController {

    @Autowired
    private PrescriptionService prescriptionService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<PrescriptionResponseDto>>> getAllPrescriptions() {
        return ResponseEntity.ok(ApiResponse.success(prescriptionService.getAllPrescriptions()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PrescriptionResponseDto>> getPrescriptionById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(prescriptionService.getPrescriptionById(id)));
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<ApiResponse<List<PrescriptionResponseDto>>> getPrescriptionsByPatient(@PathVariable Long patientId) {
        return ResponseEntity.ok(ApiResponse.success(prescriptionService.getPrescriptionsByPatient(patientId)));
    }

    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<ApiResponse<List<PrescriptionResponseDto>>> getPrescriptionsByDoctor(@PathVariable Long doctorId) {
        return ResponseEntity.ok(ApiResponse.success(prescriptionService.getPrescriptionsByDoctor(doctorId)));
    }

    @GetMapping("/appointment/{appointmentId}")
    public ResponseEntity<ApiResponse<List<PrescriptionResponseDto>>> getPrescriptionsByAppointment(@PathVariable Long appointmentId) {
        return ResponseEntity.ok(ApiResponse.success(prescriptionService.getPrescriptionsByAppointment(appointmentId)));
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_DOCTOR')")
    public ResponseEntity<ApiResponse<PrescriptionResponseDto>> createPrescription(
            @Valid @RequestBody PrescriptionRequestDto dto,
            Authentication auth,
            HttpServletRequest request) {
        String username = auth.getName();
        String clientIp = request.getRemoteAddr();
        PrescriptionResponseDto created = prescriptionService.createPrescription(dto, username, clientIp);
        return new ResponseEntity<>(ApiResponse.success("Prescription generated successfully", created), HttpStatus.CREATED);
    }
}

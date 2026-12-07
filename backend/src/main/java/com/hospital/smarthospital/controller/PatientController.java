package com.hospital.smarthospital.controller;

import com.hospital.smarthospital.dto.common.ApiResponse;
import com.hospital.smarthospital.dto.patient.PatientProfileDto;
import com.hospital.smarthospital.dto.patient.PatientRequestDto;
import com.hospital.smarthospital.dto.patient.PatientResponseDto;
import com.hospital.smarthospital.service.PatientService;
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
@RequestMapping("/api/patients")
public class PatientController {

    @Autowired
    private PatientService patientService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<PatientResponseDto>>> getAllPatients() {
        return ResponseEntity.ok(ApiResponse.success(patientService.getAllPatients()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PatientResponseDto>> getPatientById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(patientService.getPatientById(id)));
    }

    @GetMapping("/reg/{regNo}")
    public ResponseEntity<ApiResponse<PatientResponseDto>> getPatientByRegNo(@PathVariable String regNo) {
        return ResponseEntity.ok(ApiResponse.success(patientService.getPatientByRegNo(regNo)));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<PatientResponseDto>>> searchPatients(@RequestParam String query) {
        return ResponseEntity.ok(ApiResponse.success(patientService.searchPatients(query)));
    }

    @GetMapping("/{id}/profile")
    public ResponseEntity<ApiResponse<PatientProfileDto>> getPatientProfile(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(patientService.getPatientProfile(id)));
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_RECEPTIONIST', 'ROLE_DOCTOR')")
    public ResponseEntity<ApiResponse<PatientResponseDto>> createPatient(@Valid @RequestBody PatientRequestDto dto,
                                                                         Authentication auth,
                                                                         HttpServletRequest request) {
        String username = auth.getName();
        String clientIp = request.getRemoteAddr();
        PatientResponseDto created = patientService.createPatient(dto, username, clientIp);
        return new ResponseEntity<>(ApiResponse.success("Patient registered successfully", created), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_RECEPTIONIST', 'ROLE_DOCTOR')")
    public ResponseEntity<ApiResponse<PatientResponseDto>> updatePatient(@PathVariable Long id,
                                                                         @Valid @RequestBody PatientRequestDto dto,
                                                                         Authentication auth,
                                                                         HttpServletRequest request) {
        String username = auth.getName();
        String clientIp = request.getRemoteAddr();
        PatientResponseDto updated = patientService.updatePatient(id, dto, username, clientIp);
        return ResponseEntity.ok(ApiResponse.success("Patient details updated successfully", updated));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deletePatient(@PathVariable Long id,
                                                           Authentication auth,
                                                           HttpServletRequest request) {
        String username = auth.getName();
        String clientIp = request.getRemoteAddr();
        patientService.deletePatient(id, username, clientIp);
        return ResponseEntity.ok(ApiResponse.success("Patient removed successfully", null));
    }
}

package com.hospital.smarthospital.controller;

import com.hospital.smarthospital.dto.common.ApiResponse;
import com.hospital.smarthospital.dto.doctor.DoctorAvailabilityDto;
import com.hospital.smarthospital.dto.doctor.DoctorRequestDto;
import com.hospital.smarthospital.dto.doctor.DoctorResponseDto;
import com.hospital.smarthospital.service.DoctorService;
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
@RequestMapping("/api/doctors")
public class DoctorController {

    @Autowired
    private DoctorService doctorService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<DoctorResponseDto>>> getAllDoctors() {
        return ResponseEntity.ok(ApiResponse.success(doctorService.getAllDoctors()));
    }

    @GetMapping("/active")
    public ResponseEntity<ApiResponse<List<DoctorResponseDto>>> getActiveDoctors() {
        return ResponseEntity.ok(ApiResponse.success(doctorService.getActiveDoctors()));
    }

    @GetMapping("/department/{departmentId}")
    public ResponseEntity<ApiResponse<List<DoctorResponseDto>>> getDoctorsByDepartment(@PathVariable Long departmentId) {
        return ResponseEntity.ok(ApiResponse.success(doctorService.getDoctorsByDepartment(departmentId)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DoctorResponseDto>> getDoctorById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(doctorService.getDoctorById(id)));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<DoctorResponseDto>> getDoctorByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(ApiResponse.success(doctorService.getDoctorByUserId(userId)));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<DoctorResponseDto>>> searchDoctors(@RequestParam String query) {
        return ResponseEntity.ok(ApiResponse.success(doctorService.searchDoctors(query)));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<ApiResponse<DoctorResponseDto>> createDoctor(@Valid @RequestBody DoctorRequestDto dto,
                                                                       Authentication auth,
                                                                       HttpServletRequest request) {
        String username = auth.getName();
        String clientIp = request.getRemoteAddr();
        DoctorResponseDto created = doctorService.createDoctor(dto, username, clientIp);
        return new ResponseEntity<>(ApiResponse.success("Doctor registered successfully", created), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<ApiResponse<DoctorResponseDto>> updateDoctor(@PathVariable Long id,
                                                                       @Valid @RequestBody DoctorRequestDto dto,
                                                                       Authentication auth,
                                                                       HttpServletRequest request) {
        String username = auth.getName();
        String clientIp = request.getRemoteAddr();
        DoctorResponseDto updated = doctorService.updateDoctor(id, dto, username, clientIp);
        return ResponseEntity.ok(ApiResponse.success("Doctor profile updated successfully", updated));
    }

    @PutMapping("/{id}/toggle-status")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> toggleDoctorStatus(@PathVariable Long id,
                                                                Authentication auth,
                                                                HttpServletRequest request) {
        String username = auth.getName();
        String clientIp = request.getRemoteAddr();
        doctorService.toggleDoctorStatus(id, username, clientIp);
        return ResponseEntity.ok(ApiResponse.success("Doctor status updated", null));
    }

    @GetMapping("/{id}/availabilities")
    public ResponseEntity<ApiResponse<List<DoctorAvailabilityDto>>> getDoctorAvailabilities(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(doctorService.getDoctorAvailabilities(id)));
    }

    @PostMapping("/{id}/availabilities")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_DOCTOR')")
    public ResponseEntity<ApiResponse<DoctorAvailabilityDto>> addDoctorAvailability(@PathVariable Long id,
                                                                                    @Valid @RequestBody DoctorAvailabilityDto dto,
                                                                                    Authentication auth,
                                                                                    HttpServletRequest request) {
        String username = auth.getName();
        String clientIp = request.getRemoteAddr();
        DoctorAvailabilityDto created = doctorService.addDoctorAvailability(id, dto, username, clientIp);
        return new ResponseEntity<>(ApiResponse.success("Availability slot added", created), HttpStatus.CREATED);
    }

    @DeleteMapping("/availabilities/{availabilityId}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_DOCTOR')")
    public ResponseEntity<ApiResponse<Void>> deleteDoctorAvailability(@PathVariable Long availabilityId,
                                                                      Authentication auth,
                                                                      HttpServletRequest request) {
        String username = auth.getName();
        String clientIp = request.getRemoteAddr();
        doctorService.deleteDoctorAvailability(availabilityId, username, clientIp);
        return ResponseEntity.ok(ApiResponse.success("Availability slot removed", null));
    }
}

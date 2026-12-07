package com.hospital.smarthospital.controller;

import com.hospital.smarthospital.dto.common.ApiResponse;
import com.hospital.smarthospital.dto.department.DepartmentDto;
import com.hospital.smarthospital.service.DepartmentService;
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
@RequestMapping("/api/departments")
public class DepartmentController {

    @Autowired
    private DepartmentService departmentService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<DepartmentDto>>> getAllDepartments() {
        return ResponseEntity.ok(ApiResponse.success(departmentService.getAllDepartments()));
    }

    @GetMapping("/active")
    public ResponseEntity<ApiResponse<List<DepartmentDto>>> getActiveDepartments() {
        return ResponseEntity.ok(ApiResponse.success(departmentService.getActiveDepartments()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DepartmentDto>> getDepartmentById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(departmentService.getDepartmentById(id)));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<ApiResponse<DepartmentDto>> createDepartment(@Valid @RequestBody DepartmentDto dto,
                                                                       Authentication auth,
                                                                       HttpServletRequest request) {
        String username = auth.getName();
        String clientIp = request.getRemoteAddr();
        DepartmentDto created = departmentService.createDepartment(dto, username, clientIp);
        return new ResponseEntity<>(ApiResponse.success("Department created successfully", created), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<ApiResponse<DepartmentDto>> updateDepartment(@PathVariable Long id,
                                                                       @Valid @RequestBody DepartmentDto dto,
                                                                       Authentication auth,
                                                                       HttpServletRequest request) {
        String username = auth.getName();
        String clientIp = request.getRemoteAddr();
        DepartmentDto updated = departmentService.updateDepartment(id, dto, username, clientIp);
        return ResponseEntity.ok(ApiResponse.success("Department updated successfully", updated));
    }

    @PutMapping("/{id}/toggle-status")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> toggleDepartmentStatus(@PathVariable Long id,
                                                                    Authentication auth,
                                                                    HttpServletRequest request) {
        String username = auth.getName();
        String clientIp = request.getRemoteAddr();
        departmentService.toggleDepartmentStatus(id, username, clientIp);
        return ResponseEntity.ok(ApiResponse.success("Department status toggled successfully", null));
    }
}
